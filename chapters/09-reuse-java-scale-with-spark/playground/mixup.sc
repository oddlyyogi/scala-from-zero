//> using scala 3.9.0

def book(id: String, city: String, kg: Double): String =
  s"booked $id to $city, $kg kg"
println(book("Berlin", "SL-1001", 2.4))
println(book("SL-1002", "London", 5.3))
