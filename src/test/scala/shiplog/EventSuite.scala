package shiplog

class EventSuite extends munit.FunSuite:
  test("parses a good line"):
    val e = Event.parse("SL-1001,DHL,CREATED,2026-11-02T07:00Z,2.4,Berlin")
    assertEquals(e.map(_.status), Right(Status.Created))

  test("rejects an unknown status"):
    val e = Event.parse("SL-1001,DHL,DELIVRED,2026-11-02T07:00Z,2.4,Berlin")
    assertEquals(e.left.map(_.message), Left("unknown status 'DELIVRED'"))

  test("counts the columns of a short line"):
    val e = Event.parse("SL-1001,DHL,CREATED,2026-11-02T07:00Z,2.4")
    assertEquals(e, Left(ParseError.WrongColumns(5)))
