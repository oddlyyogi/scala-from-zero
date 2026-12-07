//> using scala 3.9.0

val weightKg = 12.5
val size = if weightKg > 10 then "large" else "small"
println(s"$weightKg kg is $size")

val status = "IN_TRANSIT"
val label = status match
  case "DELIVERED"  => "delivered"
  case "IN_TRANSIT" => "on the way"
  case _            => "something else"
println(label)

val price =
  val base = 4.99
  val perKg = 0.50
  base + perKg * weightKg
println(f"price: $price%.2f")

val nothing = println("println returns Unit")
println(nothing)
