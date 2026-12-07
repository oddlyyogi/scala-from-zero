package bridge

import org.apache.spark.sql.SparkSession
import org.apache.spark.sql.functions._

case class Event(shipment: String, carrier: String, status: String,
                 time: String, weight_kg: Double, city: String)

object SparkStats {
  def main(args: Array[String]): Unit = {
    val spark = SparkSession.builder().appName("shiplog")
      .master("local[*]")
      .config("spark.ui.enabled", "false").getOrCreate()
    import spark.implicits._
    val events = spark.read.option("header", "true")
      .option("inferSchema", "true").csv("../data/big.csv")
      .as[Event]
    println(s"events: ${events.count()}")
    events.printSchema()
    events.filter(_.status == "DELIVERED")
      .groupBy("carrier")
      .agg(count("*").as("delivered"),
        round(sum("weight_kg"), 1).as("kg"))
      .orderBy("carrier").show()
    events.createOrReplaceTempView("events")
    spark.sql("SELECT city, count(*) AS created FROM events " +
      "WHERE status = 'CREATED' GROUP BY city ORDER BY city").show()
    events.write.mode("overwrite").parquet("../data/events.parquet")
    val back = spark.read.parquet("../data/events.parquet")
    println(s"parquet rows: ${back.count()}")
    spark.stop()
  }
}
