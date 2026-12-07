ThisBuild / scalaVersion := "3.9.0"

lazy val root = (project in file("."))
  .settings(
    name := "shiplog",
    scalacOptions += "-language:strictEquality",
    libraryDependencies ++= Seq(
      "org.typelevel" %% "cats-effect" % "3.7.1",
      "org.http4s" %% "http4s-ember-server" % "0.23.39",
      "org.http4s" %% "http4s-dsl" % "0.23.39",
      "org.http4s" %% "http4s-circe" % "0.23.39",
      "io.circe" %% "circe-generic" % "0.14.17",
      "ch.qos.logback" % "logback-classic" % "1.6.8"
    ),
    Compile / run / fork := true,
    Compile / run / mainClass := Some("shiplog.report")
  )
