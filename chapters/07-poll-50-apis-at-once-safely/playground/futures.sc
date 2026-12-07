//> using scala 3.9.0
import scala.concurrent.*
import ExecutionContext.Implicits.global
import scala.concurrent.duration.*

val charge = Future { println("charging card"); 42 }
Thread.sleep(100)
println("before using charge")
println(Await.result(charge.zip(charge), 1.second))
val two = Future { println("charging card"); 42 }
  .zip(Future { println("charging card"); 42 })
println(Await.result(two, 1.second))

val doubled = charge.map(n => n * 2)
val sum = for a <- charge; b <- doubled yield a + b
println(Await.result(sum, 1.second))
