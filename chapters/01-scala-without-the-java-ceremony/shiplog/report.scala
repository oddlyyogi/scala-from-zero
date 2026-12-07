//> using scala 3.9.0

import scala.io.Source
import scala.util.Using
import scala.annotation.tailrec

def readLines(file: String): List[String] =
  Using.resource(Source.fromFile(file))(source =>
    source.getLines().toList)

def columns(line: String): Row =
  line.split(",")

type Row = Array[String]

def statusLabel(status: String): String =
  status match
    case "CREATED"          => "label printed"
    case "PICKED_UP"        => "picked up"
    case "IN_TRANSIT"       => "on the way"
    case "OUT_FOR_DELIVERY" => "out for delivery"
    case "DELIVERED"        => "delivered"
    case "RETURNED"         => "returned to sender"
    case other              => s"unknown status $other"

def percent(part: Int, whole: Int, digits: Int = 1): String =
  if whole == 0 then "n/a"
  else s"%.${digits}f%%".format(100.0 * part / whole)

@tailrec
def countEvents(id: String, rows: List[Row], acc: Int = 0): Int =
  if rows.isEmpty then acc
  else
    val add = if rows.head(0) == id then 1 else 0
    countEvents(id, rows.tail, acc + add)
end countEvents

@tailrec
def latestStatus(id: String, rows: List[Row], found: String): String =
  if rows.isEmpty then found
  else
    val row = rows.head
    val next = if row(0) == id then row(2) else found
    latestStatus(id, rows.tail, next)
end latestStatus

@main def report(file: String): Unit =
  val rows = readLines(file).tail.map(columns)
  var shipments = 0
  var delivered = 0
  var totalKg = 0.0
  var ids = List.empty[String]
  for row <- rows do
    if row(2) == "CREATED" then
      shipments += 1
      totalKg += row(4).toDouble
      ids = ids :+ row(0)
    else if row(2) == "DELIVERED" then
      delivered += 1
  println(s"ShipLog report for $file")
  println(s"events: ${rows.size}, shipments: $shipments")
  val rate = percent(delivered, shipments, digits = 0)
  println(s"delivered: $delivered of $shipments ($rate)")
  println(f"total weight: $totalKg%.2f kg")
  for id <- ids do
    val status = latestStatus(id, rows, "none")
    val label = statusLabel(status)
    val events = countEvents(id, rows)
    val word = if events == 1 then "event" else "events"
    println(s"  $id  $label ($events $word)")
end report
