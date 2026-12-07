package shiplog

import scala.concurrent.{Await, ExecutionContext, Future, blocking}
import scala.concurrent.duration.*
import java.util.concurrent.Executors

def timed[A](label: String)(work: => A): A =
  val start = System.nanoTime()
  val result = work
  val ms = (System.nanoTime() - start) / 1e6
  println(f"$label%-12s $ms%7.0f ms")
  result

@main def pollFutures(): Unit =
  timed("sequential"):
    Carriers.names.map(n => scala.util.Try(Carriers.check(n)))

  import ExecutionContext.Implicits.global
  val all = pollAll(mark = false)
  val counts = timed("futures")(Await.result(all, 30.seconds))
  val failed = counts.count(_ == -1)
  println(s"failed: $failed, new events: ${counts.filter(_ >= 0).sum}")
  println(s"cores: ${Runtime.getRuntime.availableProcessors}")
  timed("blocking")(Await.result(pollAll(mark = true), 30.seconds))
  val virtual = Executors.newVirtualThreadPerTaskExecutor()
  val vt = ExecutionContext.fromExecutor(virtual)
  timed("virtual")(Await.result(pollAll(false)(using vt), 30.seconds))

def pollAll(mark: Boolean)(using ExecutionContext): Future[List[Int]] =
  Future.traverse(Carriers.names): n =>
    Future(if mark then blocking(Carriers.check(n)) else Carriers.check(n))
      .recover(_ => -1)
