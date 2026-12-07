package shiplog

case class Event(
    shipment: String,
    carrier: String,
    status: Status,
    time: String,
    weightKg: Double,
    city: String
) extends Timed

object Event:
  import ParseError.*
  def parse(line: String): Parsed[Event] =
    val c = line.split(",", -1).map(_.trim)
    for
      _      <- Either.cond(c.length == 6, (), WrongColumns(c.length))
      id     <- Either.cond(c(0).nonEmpty, c(0), MissingShipment)
      status <- Status.parse(c(2))
      kg     <- c(4).toDoubleOption.toRight(BadWeight(c(4)))
    yield Event(id, c(1), status, c(3), kg, c(5))
