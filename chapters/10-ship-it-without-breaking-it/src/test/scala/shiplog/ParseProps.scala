package shiplog

import munit.ScalaCheckSuite
import org.scalacheck.{Gen, Prop}

class ParseProps extends ScalaCheckSuite:
  val ids = Gen.choose(0, 9999).map(n => f"SL-$n%04d")
  val weights = Gen.choose(0.1, 99.9)

  property("any valid id and weight parses"):
    Prop.forAll(ids, weights): (id, kg) =>
      val line = s"$id,UPS,CREATED,2026-11-02T07:00Z,$kg,Rome"
      Event.parse(line).map(_.weightKg.toDouble) == Right(kg)

  property("letters are never a weight"):
    Prop.forAll(Gen.alphaStr.suchThat(_.nonEmpty)): text =>
      val line = s"SL-0001,UPS,CREATED,2026-11-02T07:00Z,$text,Rome"
      Event.parse(line) == Left(ParseError.BadWeight(text))
