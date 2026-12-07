//> using scala 3.9.0

var calls = 0
def double(n: Int): Int =
  calls += 1
  n * 2

val numbers = (1 to 1_000_000).toList
val eager = numbers.map(double).filter(_ % 3 == 0).take(3)
println(s"eager: $eager after $calls calls")
calls = 0
val viewed = numbers.view.map(double).filter(_ % 3 == 0).take(3).toList
println(s"view:  $viewed after $calls calls")
println(LazyList.from(1).map(_ * 2).take(5).toList)

def time(label: String)(work: => Unit): Unit =
  val start = System.nanoTime()
  work
  val ms = (System.nanoTime() - start) / 1e6
  println(f"$label%-14s $ms%8.1f ms")

time("List append"):
  var l = List.empty[Int]
  for i <- 1 to 50_000 do l = l :+ i
time("List prepend"):
  var l = List.empty[Int]
  for i <- 1 to 50_000 do l = i :: l
time("Vector append"):
  var v = Vector.empty[Int]
  for i <- 1 to 50_000 do v = v :+ i

import scala.collection.mutable.ListBuffer
val seen = ListBuffer.empty[String]
seen += "SL-1001"
seen += "SL-1002"
println(seen.toList)
