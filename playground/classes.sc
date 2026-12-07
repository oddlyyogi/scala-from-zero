//> using scala 3.9.0

class Parcel(val id: String, val kg: Double)
val a = Parcel("SL-1", 2.5)
val b = Parcel("SL-1", 2.5)
println(a)
println(a == b)

case class Box(id: String, kg: Double)
val c = Box("SL-1", 2.5)
val d = Box("SL-1", 2.5)
println(c)
println(c == d)
println(c.copy(kg = 3.0))

class Counter(name: String):
  private var count = 0
  def add(n: Int): Unit = count += n
  def report: String = s"$name: $count"
val desk = Counter("scanned")
desk.add(3)
desk.add(2)
println(desk.report)
println(Set(c, d).size)

def describe(x: Any): String =
  x match
    case b: Box    => s"a box of ${b.kg} kg"
    case n: Int    => s"the number $n"
    case _         => "something else"
println(describe(c))
println(describe(42))
println(describe("hi"))

val pair = ("SL-1", 2.5)
pair match
  case (id, kg) if kg > 2 => println(s"$id is over 2 kg")
  case _ => println("light")
c match
  case whole @ Box(_, kg) => println(s"$whole weighs $kg")
Option(c) match
  case Some(Box(id, _)) => println(s"found $id")
  case None => println("nothing")
