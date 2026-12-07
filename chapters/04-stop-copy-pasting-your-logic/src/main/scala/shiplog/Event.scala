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
  def fromRow(line: String): Event =
    val c = line.split(",")
    Event(c(0), c(1), Status.fromCode(c(2)), c(3), c(4).toDouble, c(5))
