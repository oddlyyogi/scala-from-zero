//> using scala 3.9.0

into case class Label(text: String)
given Conversion[String, Label] = Label(_)
def printLabel(l: Label): Unit = println(l.text)
printLabel("fragile")
