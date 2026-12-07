package shiplog

case class Shipment(id: String, events: List[Event]):
  def now: Event = events.last
  def status: Status = now.status
  def carrier: String = events.head.carrier
  def isOpen: Boolean = !status.isFinal
  def progress: String = "#" * (status.ordinal + 1)
