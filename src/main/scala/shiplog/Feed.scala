package shiplog

trait Feed(val name: String):
  def parse(line: String): Parsed[Event]
  def hasHeader: Boolean = false
  def read(lines: List[String]): ImportReport =
    val first = if hasHeader then 2 else 1
    val body = if hasHeader then lines.drop(1) else lines
    val results =
      for (text, i) <- body.zipWithIndex if text.nonEmpty
      yield parse(text).left.map(err => RowError(i + first, text, err))
    val (errors, events) = results.partitionMap(identity)
    ImportReport(events, errors)

object CsvFeed extends Feed("csv"):
  override def hasHeader: Boolean = true
  def parse(line: String): Parsed[Event] = Event.parse(line)

open class DelimitedFeed(name: String, sep: Char) extends Feed(name):
  def parse(line: String): Parsed[Event] =
    val fields = line.split(sep).map(_.trim)
    Event.parse(fields.mkString(","))

final class FixedWidthFeed extends Feed("fixed"):
  private def cut(line: String, from: Int, to: Int): String =
    line.slice(from, to).trim
  def parse(line: String): Parsed[Event] =
    val weight = cut(line, 49, 55)
    for
      status <- Status.parse(cut(line, 14, 31))
      kg <- Kg.parse(weight)
      id <- ShipmentId.parse(cut(line, 0, 8))
    yield Event(
      id,
      cut(line, 8, 14),
      status,
      cut(line, 31, 49),
      kg,
      cut(line, 56, 80)
    )

trait Normalizing extends Feed:
  abstract override def parse(line: String): Parsed[Event] =
    super.parse(line.replace(',', '.'))

trait Tracing extends Feed:
  abstract override def parse(line: String): Parsed[Event] =
    println(s"[$name] $line")
    super.parse(line)

object Feed:
  def forFile(file: String): Feed =
    if file.endsWith(".psv") then
      new DelimitedFeed("dpd", '|') with Tracing with Normalizing
    else if file.endsWith(".txt") then FixedWidthFeed()
    else CsvFeed
