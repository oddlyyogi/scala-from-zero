package shiplog

import java.time.{Duration, OffsetDateTime}
import scala.jdk.CollectionConverters.*
import java.net.URI
import java.net.http.{HttpClient, HttpRequest, HttpResponse}
import scala.util.Try
import scala.annotation.varargs
import org.slf4j.LoggerFactory
import pricing.PriceList

object Pricing:
  def carriers: List[String] = PriceList.carriers.asScala.toList
  def quote(carrier: String, kg: Kg): Try[Option[BigDecimal]] =
    Try(Option(PriceList.quote(carrier, kg.toDouble)).map(BigDecimal(_)))
  def hours(from: String, to: String): Long =
    val start = OffsetDateTime.parse(from)
    val end = OffsetDateTime.parse(to)
    Duration.between(start, end).toHours

@throws[java.io.IOException]
def fetchStats(port: Int): String =
  val client = HttpClient.newHttpClient()
  val uri = URI.create(s"http://localhost:$port/stats")
  val request = HttpRequest.newBuilder(uri).build()
  val asText = HttpResponse.BodyHandlers.ofString()
  client.send(request, asText).body()

object ShipLogApi:
  def delivered(file: String): Int =
    CsvFeed.read(readLines(file)).events.count(_.status == Status.Delivered)
  @varargs def total(weights: Double*): Double = weights.sum
  def carriers: java.util.List[String] = Pricing.carriers.asJava

@main def prices(): Unit =
  val log = LoggerFactory.getLogger("shiplog.prices")
  log.info(s"price lists for ${Pricing.carriers.size} carriers")
  for c <- Pricing.carriers do println(s"$c ${Pricing.quote(c, Kg(2.4))}")
  println(Pricing.quote("UPS", Kg(-1.0)))
  val trip = Pricing.hours("2026-11-02T07:00Z", "2026-11-05T03:00Z")
  println(s"SL-1001 took $trip h")

@main def statsClient(): Unit = println(fetchStats(8080))
