package shiplog

opaque type ShipmentId = String

object ShipmentId:
  def parse(text: String): Parsed[ShipmentId] =
    if text.matches("SL-[0-9]{4}") then Right(text)
    else Left(ParseError.BadShipmentId(text))
  extension (id: ShipmentId) def value: String = id
  given Ordering[ShipmentId] = Ordering.String
  given CanEqual[ShipmentId, ShipmentId] = CanEqual.derived

opaque type Kg = Double

object Kg:
  val zero: Kg = 0.0
  def apply(value: Double): Kg = value
  def parse(text: String): Parsed[Kg] =
    text.toDoubleOption.filter(_ > 0).toRight(ParseError.BadWeight(text))
  given Ordering[Kg] = Ordering.Double.TotalOrdering

extension (kg: Kg)
  def +(other: Kg): Kg = kg + other
  def >(other: Kg): Boolean = kg > other
  def toDouble: Double = kg
  def /(count: Int): Kg = kg / count
