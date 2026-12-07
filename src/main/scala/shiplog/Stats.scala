package shiplog

object Stats:
  def shipments(events: List[Event]): List[Shipment] =
    events
      .groupBy(e => e.shipment)
      .map((id, evs) => Shipment(id, evs))
      .toList
      .sortBy(s => s.id)

  def weightByCarrier(ships: List[Shipment]): Map[String, Kg] =
    ships.groupMapReduce(_.carrier)(_.weightKg)(_ + _)

  def countByStatus(ships: List[Shipment]): Map[Status, Int] =
    ships.groupMapReduce(_.status)(_ => 1)(_ + _)

  def deliveriesPerDay(events: List[Event]): Map[String, Int] =
    events
      .filter(_.status == Status.Delivered)
      .groupBy(_.time.take(10))
      .map((day, evs) => (day, evs.size))

  def moves(ships: List[Shipment]): List[(String, Int)] =
    ships
      .flatMap(s => s.events.zip(s.events.tail))
      .map((a, b) => s"${a.status} -> ${b.status}")
      .groupMapReduce(m => m)(_ => 1)(_ + _)
      .toList
      .sortBy((move, n) => (-n, move))
