ThisBuild / scalaVersion := "3.9.0"

lazy val root = (project in file("."))
  .settings(
    name := "shiplog",
    Compile / run / mainClass := Some("shiplog.report")
  )
