//> using scala 3.9.0

println("2.5".toDoubleOption)
println("two".toDoubleOption)
println("2.5".toDoubleOption.map(kg => kg * 2))
println("two".toDoubleOption.getOrElse(0.0))
println(Option(System.getenv("NO_SUCH_VARIABLE")))

import scala.util.{Failure, Success, Try}
println(Try("2.5".toDouble))
val bad = Try("two".toDouble)
bad match
  case Success(kg) => println(s"weight $kg")
  case Failure(e)  => println(s"failed: ${e.getMessage}")

println("2.5".toDoubleOption.filter(kg => kg > 0))
println("two".toDoubleOption.fold("no weight")(kg => s"$kg kg"))
println("two".toDoubleOption.orElse("1.0".toDoubleOption))
println(List("1.5", "x", "2.0").map(_.toDoubleOption).flatten)

val parsed =
  try "two".toDouble
  catch case e: NumberFormatException => -1.0
  finally println("finally runs either way")
println(parsed)

val kg: Either[String, Double] =
  "two".toDoubleOption.toRight("not a number")
println(kg)
println("2.5".toDoubleOption.toRight("not a number").map(_ * 2))

val total =
  for
    a <- "1.5".toDoubleOption
    b <- "2.5".toDoubleOption
  yield a + b
println(total)

println(kg.fold(err => s"rejected: $err", v => s"ok: $v"))
val all = List("1.5", "x", "2.0").map(t => t.toDoubleOption.toRight(t))
val (badTexts, numbers) = all.partitionMap(identity)
println(s"bad texts: $badTexts, numbers: $numbers")
