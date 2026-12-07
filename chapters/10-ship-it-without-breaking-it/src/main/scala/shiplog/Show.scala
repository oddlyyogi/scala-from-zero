package shiplog

trait Show[A]:
  extension (a: A) def show: String

object Show:
  given Show[Kg]:
    extension (kg: Kg) def show: String = f"${kg.toDouble}%.2f kg"
  given Show[Status]:
    extension (s: Status) def show: String = s.label
  given Show[Event]:
    extension (e: Event)
      def show: String =
        s"${e.shipment} ${e.status.show} in ${e.city}, ${e.weightKg.show}"
  given Show[RowError]:
    extension (r: RowError)
      def show: String =
        s"line ${r.line}: ${r.error.message}"

def printAll[A: Show](title: String, items: List[A]): Unit =
  println(s"$title: ${items.map(_.show).mkString(", ")}")

def describe[A](item: A)(using s: Show[A]): String = item.show
