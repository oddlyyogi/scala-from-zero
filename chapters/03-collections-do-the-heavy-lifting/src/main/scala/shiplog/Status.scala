package shiplog

enum Status(val code: String, val label: String):
  case Created        extends Status("CREATED", "label printed")
  case PickedUp       extends Status("PICKED_UP", "picked up")
  case InTransit      extends Status("IN_TRANSIT", "on the way")
  case OutForDelivery extends Status("OUT_FOR_DELIVERY", "out for delivery")
  case Delivered      extends Status("DELIVERED", "delivered")
  case Returned       extends Status("RETURNED", "returned to sender")

  def isFinal: Boolean = this == Delivered || this == Returned

object Status:
  def fromCode(code: String): Status =
    values.find(s => s.code == code)
      .getOrElse(throw IllegalArgumentException(s"unknown status: $code"))
