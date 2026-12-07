package shiplog

import scala.io.Source
import scala.util.Using

def readLines(file: String): List[String] =
  Using.resource(Source.fromFile(file))(source =>
    source.getLines().toList)

def percent(part: Int, whole: Int, digits: Int = 1): String =
  if whole == 0 then "n/a"
  else s"%.${digits}f%%".format(100.0 * part / whole)

object Heavy:
  def unapply(e: Event): Option[Double] =
    if e.weightKg > 10 then Some(e.weightKg) else None

def note(e: Event): String =
  e match
    case Event(_, _, Status.Delivered, _, _, city) => s"in $city"
    case Heavy(kg) => s"heavy parcel, $kg kg"
    case x if x.status == Status.Returned => "call the customer"
    case _ => ""

@main def report(file: String): Unit =
  val events = readLines(file).tail.map(Event.fromRow)
  var shipments = 0
  var delivered = 0
  var totalKg = 0.0
  var ids = List.empty[String]
  for e <- events do
    if e.status == Status.Created then
      shipments += 1
      totalKg += e.weightKg
      ids = ids :+ e.shipment
    else if e.status == Status.Delivered then
      delivered += 1
  println(s"ShipLog report for $file")
  println(s"events: ${events.size}, shipments: $shipments")
  val rate = percent(delivered, shipments, digits = 0)
  println(s"delivered: $delivered of $shipments ($rate)")
  println(f"total weight: $totalKg%.2f kg")
  var open = 0
  for id <- ids do
    val ship = Shipment(id, events.filter(e => e.shipment == id))
    if ship.isOpen then open += 1
    val check = Moves.describe(Moves.check(ship.events))
    val bar = f"${ship.progress}%-6s"
    val line = s"  $id  $bar ${ship.status.label} ($check)"
    println(s"$line  ${note(ship.now)}")
  println(s"still open: $open")
end report
