package shiplog

class MovesSuite extends munit.FunSuite:
  def ev(status: Status, time: String): Event =
    Event.parse(s"SL-0001,UPS,${status.code},$time,1.0,Rome").toOption.get

  test("a normal journey is valid"):
    val events = List(ev(Status.Created, "T1"), ev(Status.PickedUp, "T2"))
    assertEquals(Moves.check(events), Valid)

  test("delivered before pickup is a bad move"):
    val events = List(ev(Status.Created, "T1"), ev(Status.Delivered, "T2"))
    val expected = BadMove(Status.Created, Status.Delivered, "T2")
    assertEquals(Moves.check(events), expected)

  test("weight by carrier matches the sample file"):
    val events = CsvFeed.read(readLines("data/shipments.csv")).events
    val fedex = Stats.weightByCarrier(Stats.shipments(events))("FedEx")
    assertEqualsDouble(fedex.toDouble, 20.25, 1e-9)
