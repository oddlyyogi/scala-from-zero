//> using scala 3.9.0

enum Size:
  case Small, Medium, Large

println(Size.values.toList)
println(Size.valueOf("Large"))
println(Size.Large.ordinal)
