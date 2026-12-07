package shiplog

case class Event(
    shipment: ShipmentId,
    carrier: String,
    status: Status,
    time: String,
    weightKg: Kg,
    city: String
) extends Timed

object Event:
  import ParseError.*
  def parse(line: String): Parsed[Event] =
    val c = line.split(",", -1).map(_.trim)
    for
      _      <- Either.cond(c.length == 6, (), WrongColumns(c.length))
      id     <- ShipmentId.parse(c(0))
      status <- Status.parse(c(2))
      kg     <- Kg.parse(c(4))
    yield Event(id, c(1), status, c(3), kg, c(5))
