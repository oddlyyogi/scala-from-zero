//> using scala 3.9.0
//> using dep org.typelevel::cats-effect:3.7.1
import cats.effect.IO
import cats.effect.unsafe.implicits.global

val charge = IO.println("charging card").as(42)
println("before using charge")
println(charge.both(charge).unsafeRunSync())
