//> using scala 3.9.0

println("Hello, ShipLog")

val carrier = "DHL"
var parcels = 3
parcels = parcels + 2
val weightKg = 2.4
val express: Boolean = true
val size: Char = 'M'
val tracking: Long = 4_000_000_123L
println(carrier.toLowerCase)
println(carrier.take(2) + carrier.reverse)

println(s"$carrier carries $parcels parcels")
println(s"total weight: ${parcels * weightKg} kg")
println(f"one parcel: $weightKg%.2f kg")
println(raw"saved to C:\data\new.csv")
