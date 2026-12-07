package shiplog

@main def track(file: String, id: String): Unit =
  val events = Feed.forFile(file).read(readLines(file)).events
  val latest: Option[Event] =
    events.filter(_.shipment == id).lastOption
  val contact = Option(System.getenv("SHIPLOG_CONTACT"))
    .getOrElse("the support desk")
  latest match
    case Some(e) =>
      println(s"$id: ${e.status.label} in ${e.city} at ${e.time}")
    case None => println(s"$id: no such shipment, please ask $contact")
