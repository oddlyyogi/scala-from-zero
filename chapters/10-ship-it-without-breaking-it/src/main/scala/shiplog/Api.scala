package shiplog

import io.circe.Codec

case class ShipmentView(
    id: String,
    status: String,
    city: String,
    kg: Double,
    events: Int
) derives Codec.AsObject

object ShipmentView:
  def of(s: Shipment): ShipmentView =
    ShipmentView(
      s.id.value,
      s.status.label,
      s.now.city,
      s.weightKg.toDouble,
      s.events.size
    )

case class NewEvent(
    shipment: String,
    carrier: String,
    status: String,
    time: String,
    weightKg: Double,
    city: String
) derives Codec.AsObject:
  def toLine: String = s"$shipment,$carrier,$status,$time,$weightKg,$city"

case class Problem(error: String) derives Codec.AsObject
case class StatsView(shipments: Int, open: Int, kg: Double)
    derives Codec.AsObject
