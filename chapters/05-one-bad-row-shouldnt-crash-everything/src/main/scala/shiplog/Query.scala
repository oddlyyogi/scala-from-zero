package shiplog

type EventFilter = Event => Boolean

object Query:
  val delivered: EventFilter = _.status == Status.Delivered
  def byCarrier(name: String): EventFilter = e => e.carrier == name
  def heavierThan(kg: Double)(e: Event): Boolean = e.weightKg > kg
  def allOf(filters: EventFilter*): EventFilter =
    e => filters.forall(f => f(e))

  val upperCity: Event => Event =
    e => e.copy(city = e.city.toUpperCase)
  val show: Event => String =
    e => s"${e.shipment} ${e.status} ${e.city}"
  val pipeline: Event => String = upperCity andThen show

  def countBy[A, K](items: List[A])(key: A => K): Map[K, Int] =
    items.groupMapReduce(key)(_ => 1)(_ + _)

  def deliveredCities(events: List[Event]): List[String] =
    events.collect { case Event(_, _, Status.Delivered, _, _, c) => c }

  def latest[A <: Timed](items: List[A]): A = items.maxBy(_.time)

@main def search(file: String, carrier: String, minKg: Double): Unit =
  val events = Feed.forFile(file).read(readLines(file)).events
  val wanted =
    Query.allOf(Query.byCarrier(carrier), Query.heavierThan(minKg))
  events.filter(wanted).map(Query.pipeline).foreach(println)
  println(Query.countBy(events)(_.carrier))
  println(s"latest event: ${Query.latest(events).time}")
  println(Query.deliveredCities(events).sorted.mkString(", "))
