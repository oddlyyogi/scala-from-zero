package shiplog

enum ParseError(val message: String) derives CanEqual:
  case WrongColumns(found: Int)
      extends ParseError(s"expected 6 columns, found $found")
  case UnknownStatus(code: String) extends ParseError(s"unknown status '$code'")
  case BadWeight(text: String)
      extends ParseError(s"weight '$text' is not a number")
  case BadShipmentId(text: String)
      extends ParseError(s"'$text' is not a shipment id")

type Parsed[A] = Either[ParseError, A]

case class RowError(line: Int, text: String, error: ParseError)

case class ImportReport(events: List[Event], errors: List[RowError])
