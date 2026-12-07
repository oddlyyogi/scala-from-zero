package shiplog

import cats.effect.{IO, Ref}
import munit.CatsEffectSuite
import org.http4s.*
import org.http4s.implicits.*

class RoutesSuite extends CatsEffectSuite:
  def app: IO[HttpApp[IO]] =
    val events = CsvFeed.read(readLines("data/shipments.csv")).events
    Ref.of[IO, List[Event]](events).map(Routes(_).api.orNotFound)

  test("GET a known shipment"):
    for
      a <- app
      r <- a.run(Request(Method.GET, uri"/shipments/SL-1003"))
      body <- r.as[String]
    yield
      assertEquals(r.status, Status.Ok)
      assert(body.contains("on the way"))

  test("POST with an unknown status is a 400"):
    val json = """{"shipment":"SL-1010","carrier":"UPS","status":"LOST",
      "time":"2026-11-07T10:00Z","weightKg":1.0,"city":"Oslo"}"""
    app
      .flatMap(_.run(Request(Method.POST, uri"/events").withEntity(json)))
      .map(r => assertEquals(r.status, Status.BadRequest))
