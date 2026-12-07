package shiplog

case class Shipment(id: ShipmentId, events: List[Event]):
  def now: Event = events.last
  def status: Status = now.status
  def carrier: String = events.head.carrier
  def weightKg: Kg = events.head.weightKg
  def isOpen: Boolean = !status.isFinal
  def progress: String = "#" * (status.ordinal + 1)
