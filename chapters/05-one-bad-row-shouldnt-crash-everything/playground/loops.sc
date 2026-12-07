//> using scala 3.9.0

var day = 1
while day <= 3 do
  println(s"day $day: checking parcels")
  day += 1

for d <- 1 to 3 do println(s"to: $d")
for d <- 1 until 3 do println(s"until: $d")
for d <- 1 to 10 if d % 5 == 0 do println(s"fifth: $d")

val doubled = for d <- 1 to 3 yield d * 2
println(doubled)
