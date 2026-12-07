package shiplog

import java.nio.file.{Files, Path}
import scala.util.Random

@main def generate(shipments: Int): Unit =
  val rnd = Random(42)
  val carriers = Vector("DHL", "DPD", "FedEx", "UPS")
  val cities = Vector("Berlin", "London", "Paris", "Madrid")
  val steps = Vector(
    "CREATED",
    "PICKED_UP",
    "IN_TRANSIT",
    "OUT_FOR_DELIVERY",
    "DELIVERED"
  )
  val lines = Iterator.range(0, shipments).flatMap { n =>
    val id = f"SL-${n % 10000}%04d"
    val c = carriers(rnd.nextInt(4))
    val city = cities(rnd.nextInt(4))
    val kg = 0.2 + rnd.nextInt(200) / 10.0
    val day = 1 + rnd.nextInt(28)
    val k = 1 + rnd.nextInt(5)
    steps
      .take(k)
      .zipWithIndex
      .map((st, i) =>
        f"$id,$c,$st,2026-11-$day%02dT${8 + i}%02d:00Z,$kg%.1f,$city"
      )
  }
  val out = Files.newBufferedWriter(Path.of("data/big.csv"))
  try
    out.write("shipment,carrier,status,time,weight_kg,city\n")
    lines.foreach(l => out.write(l + "\n"))
  finally out.close()
