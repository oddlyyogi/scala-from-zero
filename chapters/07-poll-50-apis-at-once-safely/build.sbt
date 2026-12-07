ThisBuild / scalaVersion := "3.9.0"

lazy val root = (project in file("."))
  .settings(
    name := "shiplog",
    scalacOptions += "-language:strictEquality",
    libraryDependencies += "org.typelevel" %% "cats-effect" % "3.7.1",
    Compile / run / fork := true,
    Compile / run / mainClass := Some("shiplog.report")
  )
