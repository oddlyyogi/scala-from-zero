package shiplog

import scala.annotation.tailrec
import Status.*

sealed trait Check derives CanEqual
case object Valid extends Check
case class BadMove(from: Status, to: Status, at: String) extends Check
case class OutOfOrder(before: String, after: String) extends Check

object Moves:
  def allowed(from: Status, to: Status): Boolean =
    (from, to) match
      case (Created, PickedUp)                     => true
      case (PickedUp, InTransit)                   => true
      case (InTransit, OutForDelivery | Delivered) => true
      case (OutForDelivery, Delivered)             => true
      case (InTransit | OutForDelivery, Returned)  => true
      case _                                       => false

  @tailrec
  def check(events: List[Event]): Check =
    events match
      case a :: b :: _ if b.time < a.time => OutOfOrder(a.time, b.time)
      case a :: b :: rest if allowed(a.status, b.status) => check(b :: rest)
      case a :: b :: _ => BadMove(a.status, b.status, b.time)
      case _           => Valid

  def describe(result: Check): String =
    result match
      case Valid                 => "ok"
      case BadMove(from, to, at) => s"impossible: $from -> $to at $at"
      case OutOfOrder(a, b)      => s"out of order: $b is before $a"
