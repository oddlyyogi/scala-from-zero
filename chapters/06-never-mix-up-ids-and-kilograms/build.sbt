ThisBuild / scalaVersion := "3.9.0"

lazy val root = (project in file("."))
  .settings(
    name := "shiplog",
    scalacOptions += "-language:strictEquality",
    Compile / run / mainClass := Some("shiplog.report")
  )
