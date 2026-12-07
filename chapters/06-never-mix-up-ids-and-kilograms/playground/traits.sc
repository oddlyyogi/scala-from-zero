//> using scala 3.9.0

class Van:
  def load(kg: Double): String = s"loaded $kg kg"
  def drive(city: String): String = s"driving to $city"
  def service(): String = "oil changed"

class Courier(private val van: Van):
  export van.{load, drive}

val c = Courier(Van())
println(c.load(12.5))
println(c.drive("Berlin"))
