package shiplog

import cats.effect.{IO, IOApp, Ref}
import cats.syntax.all.*
import com.comcast.ip4s.*
import org.http4s.ember.server.EmberServerBuilder
import scala.concurrent.duration.*

object Server extends IOApp.Simple:
  def port: Port =
    sys.env
      .get("SHIPLOG_PORT")
      .flatMap(_.toIntOption)
      .flatMap(Port.fromInt)
      .getOrElse(port"8080")

  def run: IO[Unit] =
    for
      lines <- IO.blocking(readLines("data/shipments.csv"))
      store <- Ref.of[IO, List[Event]](CsvFeed.read(lines).events)
      app = (Routes(store).api <+> Page.routes(store)).orNotFound
      _ <- EmberServerBuilder
        .default[IO]
        .withHost(host"localhost")
        .withPort(port)
        .withHttpApp(app)
        .withShutdownTimeout(5.seconds)
        .build
        .evalTap(s => IO.println(s"ShipLog listening on ${s.address}"))
        .onFinalize(IO.println("ShipLog stopped"))
        .useForever
    yield ()
