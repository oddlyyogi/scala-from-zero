//> using scala 3.9.0

val monday = Set("DHL", "UPS", "FedEx")
val tuesday = Set("DHL", "DPD")
println(monday union tuesday)
println(monday intersect tuesday)
println(monday diff tuesday)

val rates = Map("DHL" -> 4.99, "UPS" -> 5.49)
val more = rates + ("DPD" -> 3.99)
println(s"$rates and $more")
println(s"${more.get("DPD")} ${more.get("FedEx")}")

val queue = Vector("SL-1001", "SL-1002", "SL-1003")
println(s"${queue(1)} ${queue.updated(1, "SL-9999")}")
