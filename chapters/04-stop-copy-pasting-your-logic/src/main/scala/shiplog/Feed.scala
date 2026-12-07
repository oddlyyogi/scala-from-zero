package shiplog

trait Feed(val name: String):
  def parse(line: String): Event
  def hasHeader: Boolean = false
  def read(lines: List[String]): List[Event] =
    val body = if hasHeader then lines.drop(1) else lines
    body.filter(_.nonEmpty).map(parse)

object CsvFeed extends Feed("csv"):
  override def hasHeader: Boolean = true
  def parse(line: String): Event = Event.fromRow(line)

open class DelimitedFeed(name: String, sep: Char) extends Feed(name):
  def parse(line: String): Event =
    val fields = line.split(sep).map(_.trim)
    Event.fromRow(fields.mkString(","))

final class FixedWidthFeed extends Feed("fixed"):
  private def cut(line: String, from: Int, to: Int): String =
    line.slice(from, to).trim
  def parse(line: String): Event =
    val status = Status.fromCode(cut(line, 14, 31))
    val kg = cut(line, 49, 55).toDouble
    Event(cut(line, 0, 8), cut(line, 8, 14), status,
      cut(line, 31, 49), kg, cut(line, 56, 80))

trait Normalizing extends Feed:
  abstract override def parse(line: String): Event =
    super.parse(line.replace(',', '.'))

trait Tracing extends Feed:
  abstract override def parse(line: String): Event =
    println(s"[$name] $line")
    super.parse(line)

object Feed:
  def forFile(file: String): Feed =
    if file.endsWith(".psv") then
      new DelimitedFeed("dpd", '|') with Tracing with Normalizing
    else if file.endsWith(".txt") then FixedWidthFeed()
    else CsvFeed
