package shiplog

import scala.io.Source
import scala.util.{Failure, Success, Try, Using}
import Show.given

def readLines(file: String): List[String] =
  Using.resource(Source.fromFile(file))(source => source.getLines().toList)

def writeLines(file: String, lines: List[String]): Try[Unit] =
  val text = lines.mkString("", "\n", "\n")
  Try(java.nio.file.Files.writeString(java.nio.file.Path.of(file), text))
    .map(_ => ())

def percent(part: Int, whole: Int, digits: Int = 1): String =
  if whole == 0 then "n/a"
  else s"%.${digits}f%%".format(100.0 * part / whole)

object Heavy:
  def unapply(e: Event): Option[Kg] =
    if e.weightKg > Kg(10) then Some(e.weightKg) else None

def note(e: Event): String =
  e match
    case Event(_, _, Status.Delivered, _, _, city) => s"in $city"
    case Heavy(kg)                                 => s"heavy parcel, $kg kg"
    case x if x.status == Status.Returned          => "call the customer"
    case _                                         => ""

def printReport(file: String, imported: ImportReport): Unit =
  val events = imported.events
  val ships = Stats.shipments(events)
  val delivered = ships.count(s => s.status == Status.Delivered)
  val totalKg = ships.foldLeft(Kg.zero)((total, s) => total + s.weightKg)
  println(s"ShipLog report for $file")
  println(s"events: ${events.size}, shipments: ${ships.size}")
  val rate = percent(delivered, ships.size, digits = 0)
  println(s"delivered: $delivered of ${ships.size} ($rate)")
  println(f"total weight: $totalKg%.2f kg")
  for (ship, i) <- ships.zipWithIndex do
    val check = Moves.describe(Moves.check(ship.events))
    val bar = f"${ship.progress}%-6s"
    val line = s"  ${i + 1}. ${ship.id}  $bar ${ship.status.label} ($check)"
    println(s"$line  ${note(ship.now)}")
  println(s"still open: ${ships.count(_.isOpen)}")
  println("weight by carrier:")
  for (carrier, kg) <- Stats.weightByCarrier(ships).toList.sorted do
    println(f"  $carrier%-6s $kg%6.2f kg")
  println("shipments by status:")
  for (status, n) <- Stats.countByStatus(ships).toList.sortBy(_._1.ordinal)
  do println(s"  $status: $n")
  val perDay = Stats.deliveriesPerDay(events)
  println("deliveries per day:")
  for d <- 2 to 6 do
    val day = f"2026-11-$d%02d"
    println(s"  $day ${"*" * perDay.getOrElse(day, 0)}")
  println("most common moves:")
  for (move, n) <- Stats.moves(ships).take(3) do println(s"  $move  x$n")
  val carriers = ships.map(_.carrier).distinct.sorted
  println(s"carriers: ${carriers.mkString(", ")}")
  val cities = ships.map(_.now.city).distinct.sorted
  println(s"cities: ${cities.mkString(" / ")}")
  val (open, closed) = ships.partition(_.isOpen)
  println(s"open: ${open.size}, closed: ${closed.size}")
  ships.maxByOption(_.weightKg) match
    case Some(h) =>
      println(s"heaviest: ${h.id} (${h.weightKg} kg)")
    case None => println("heaviest: none")
  val top = ships.sortBy(_.weightKg)(using Ordering[Kg].reverse).take(3)
  val names = top.map(s => s"${s.id} ${s.weightKg.show}")
  println(s"heaviest three: ${names.mkString(", ")}")
  val avg = if ships.isEmpty then Kg.zero else totalKg / ships.size
  println(s"average weight: ${avg.show}")
  println(s"any over 10 kg: ${ships.exists(_.weightKg > Kg(10))}")
  println(s"all weighed: ${ships.forall(_.weightKg > Kg.zero)}")
  val openIds = for ship <- ships if ship.isOpen yield ship.id
  println(s"open shipments: ${openIds.mkString(", ")}")
  val pairs =
    for c <- carriers; s <- ships if s.isOpen && s.carrier == c
    yield s"$c: ${s.id}"
  println(s"open by carrier: ${pairs.mkString(", ")}")
  println(s"rejected rows: ${imported.errors.size}")
  for err <- imported.errors do println(s"  ${err.show}")
  if imported.errors.nonEmpty then
    val out = file.replace(".csv", ".rejected.csv")
    if out == file then println("not saving: no .csv in the file name")
    else
      writeLines(out, imported.errors.map(_.text)) match
        case Success(_) => println(s"saved rejected rows to $out")
        case Failure(e) => println(s"could not save $out: ${e.getMessage}")
end printReport

@main def report(file: String): Unit =
  Try(readLines(file)) match
    case Success(lines) => printReport(file, Feed.forFile(file).read(lines))
    case Failure(e)     => println(s"cannot read $file: ${e.getMessage}")
