package shiplog

import cats.effect.{IO, Ref}
import org.http4s.*
import org.http4s.dsl.io.*
import org.http4s.headers.`Content-Type`
import Show.given

object Page:
  def cell(text: String): String = s"<td>$text</td>"
  def row(s: Shipment): String =
    List(s.id.value, s.status.label, s.now.city, s.weightKg.show)
      .map(cell)
      .mkString("<tr>", "", "</tr>")

  val style = "body{font:20px sans-serif;background:#111;color:#eee}"
  val cells = "td,th{padding:8px 24px;border-bottom:1px solid #333}"

  def html(ships: List[Shipment]): String =
    s"<style>$style $cells</style>" +
      s"<h1>ShipLog: ${ships.count(_.isOpen)} open shipments</h1>" +
      List("ID", "Status", "City", "Weight")
        .map(h => s"<th>$h</th>")
        .mkString("<table><tr>", "", "</tr>") +
      ships.map(row).mkString + "</table>"

  def routes(store: Ref[IO, List[Event]]): HttpRoutes[IO] =
    HttpRoutes.of[IO]:
      case GET -> Root =>
        store.get
          .flatMap(events => Ok(html(Stats.shipments(events))))
          .map(_.withContentType(`Content-Type`(MediaType.text.html)))
