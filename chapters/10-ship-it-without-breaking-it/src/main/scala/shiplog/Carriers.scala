package shiplog

object Carriers:
  val names: List[String] = (1 to 50).toList.map(n => f"carrier-$n%02d")

  def check(name: String): Int =
    Thread.sleep(200)
    if name.endsWith("7") then throw RuntimeException(s"$name: 503")
    name.takeRight(2).toInt % 4
