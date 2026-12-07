package shiplog

import cats.effect.{IO, IOApp, Ref, Resource}
import cats.syntax.all.*
import cats.effect.syntax.all.*
import scala.concurrent.duration.*

object PollIO extends IOApp.Simple:
  def check(name: String): IO[Int] =
    IO.sleep(200.millis) >>
      (if name.endsWith("7")
       then IO.raiseError(RuntimeException(s"$name: 503"))
       else IO.pure(name.takeRight(2).toInt % 4))

  def retry[A](io: IO[A], left: Int, delay: FiniteDuration): IO[A] =
    io.handleErrorWith: e =>
      if left <= 0 then IO.raiseError(e)
      else IO.println(s"retry in $delay: ${e.getMessage}") >>
        IO.sleep(delay) >> retry(io, left - 1, delay * 2)

  val pool: Resource[IO, String] =
    Resource.make(IO.println("open pool").as("pool"))(_ =>
      IO.println("close pool"))

  def run: IO[Unit] = pool.use: _ =>
    for
      failures <- Ref.of[IO, Int](0)
      start    <- IO.monotonic
      counts   <- Carriers.names.parTraverseN(10): n =>
        retry(check(n), 2, 100.millis).timeout(2.seconds)
          .handleErrorWith(_ => failures.update(_ + 1).as(0))
      end      <- IO.monotonic
      f        <- failures.get
      ms = (end - start).toMillis
      _ <- IO.println(s"polled ${counts.size} in $ms ms")
      _ <- IO.println(s"failed: $f, new events: ${counts.sum}")
      t0       <- IO.monotonic
      _        <- Carriers.names.parTraverseN(50)(n =>
                    IO.blocking(Carriers.check(n)).attempt)
      t1       <- IO.monotonic
      _ <- IO.println(s"blocking round: ${(t1 - t0).toMillis} ms")
      slow     <- (IO.sleep(5.seconds) >> IO.println("never"))
                    .onCancel(IO.println("cancelled")).start
      _        <- IO.sleep(100.millis) >> slow.cancel
      winner   <- IO.race(check("carrier-01"),
                    check("carrier-02").delayBy(500.millis))
      _        <- IO.println(s"race winner: $winner")
    yield ()
