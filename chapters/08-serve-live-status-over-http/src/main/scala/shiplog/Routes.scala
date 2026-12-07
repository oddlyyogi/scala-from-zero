package shiplog

import cats.effect.{IO, Ref}
import org.http4s.*
import org.http4s.circe.CirceEntityCodec.*
import org.http4s.dsl.io.*

given CanEqual[Method, Method] = CanEqual.derived
given CanEqual[Uri.Path, Uri.Path] = CanEqual.derived

object CarrierParam
    extends OptionalQueryParamDecoderMatcher[String]("carrier")

class Routes(store: Ref[IO, List[Event]]):
  val api: HttpRoutes[IO] = HttpRoutes.of[IO]:
    case GET -> Root / "shipments" / id =>
      for
        events <- store.get
        found = Stats.shipments(events).find(_.id.value == id)
        resp <- found match
          case Some(s) => Ok(ShipmentView.of(s))
          case None    => NotFound(Problem(s"no shipment $id"))
      yield resp
    case GET -> Root / "stats" :? CarrierParam(carrier) =>
      store.get.flatMap { events =>
        def wanted(s: Shipment) = carrier.forall(_ == s.carrier)
        val ships = Stats.shipments(events).filter(wanted)
        val kg = ships.foldLeft(Kg.zero)((t, s) => t + s.weightKg)
        Ok(StatsView(ships.size, ships.count(_.isOpen), kg.toDouble))
      }
    case req @ POST -> Root / "events" =>
      req.attemptAs[NewEvent].value.flatMap {
        case Left(failure) => BadRequest(Problem(failure.message))
        case Right(n)      => save(n)
      }

  def save(n: NewEvent): IO[Response[IO]] =
    Event.parse(n.toLine) match
      case Left(err) => BadRequest(Problem(err.message))
      case Right(e)  => store.update(_ :+ e) >> Created(Problem("stored"))
