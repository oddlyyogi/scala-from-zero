//> using scala 3.9.0

lazy val config =
  println("loading config")
  "fast"
println("before")
println(config)
println(config)

def unless(cond: Boolean)(action: => Unit): Unit =
  if !cond then action
unless(false):
  println("the block ran")

val ids = LazyList.iterate(1001)(_ + 1).map(n => s"SL-$n")
println(ids.take(3).toList)

class Parcel(val kg: Double)
class Fragile(kg: Double) extends Parcel(kg)
val fragiles: List[Fragile] = List(Fragile(1.0))
val parcels: List[Parcel] = fragiles
trait Printer[-A]:
  def print(a: A): String
val anyParcel: Printer[Parcel] = p => s"parcel ${p.kg} kg"
val forFragile: Printer[Fragile] = anyParcel
println(forFragile.print(Fragile(1.5)))
println(parcels.size)
