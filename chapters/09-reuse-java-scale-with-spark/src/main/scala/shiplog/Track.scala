package shiplog

import Show.given

@main def track(file: String, id: String): Unit =
  val events = Feed.forFile(file).read(readLines(file)).events
  val wanted = ShipmentId.parse(id).toOption
  val latest: Option[Event] =
    events.filter(e => wanted.contains(e.shipment)).lastOption
  val contact = Option(System.getenv("SHIPLOG_CONTACT"))
    .getOrElse("the support desk")
  latest match
    case Some(e) =>
      println(s"$id: ${e.show} at ${e.time}")
    case None => println(s"$id: no such shipment, please ask $contact")
  printAll("latest weights", events.takeRight(2).map(_.weightKg))
  println(summon[Show[Kg]].getClass.getSimpleName)
  val grams: Show[Kg] = new Show[Kg]:
    extension (kg: Kg) def show: String = f"${kg.toDouble * 1000}%.0f g"
  println(describe(Kg(2.4))(using grams))
