ThisBuild / scalaVersion := "3.9.0"

lazy val root = (project in file("."))
  .settings(
    name := "shiplog",
    scalacOptions += "-language:strictEquality",
    scalacOptions ++= Seq("-Wunused:all", "-deprecation"),
    scalacOptions ++= (if (sys.env.contains("CI")) Seq("-Werror") else Nil),
    libraryDependencies ++= Seq(
      "org.typelevel" %% "cats-effect" % "3.7.1",
      "org.http4s" %% "http4s-ember-server" % "0.23.39",
      "org.http4s" %% "http4s-dsl" % "0.23.39",
      "org.http4s" %% "http4s-circe" % "0.23.39",
      "io.circe" %% "circe-generic" % "0.14.17",
      "org.scalameta" %% "munit" % "1.3.6" % Test,
      "org.typelevel" %% "munit-cats-effect" % "2.2.1" % Test,
      "org.scalameta" %% "munit-scalacheck" % "1.3.1" % Test,
      "ch.qos.logback" % "logback-classic" % "1.6.8"
    ),
    assembly / mainClass := Some("shiplog.Server"),
    assembly / assemblyMergeStrategy := {
      case x if x.endsWith("module-info.class") => MergeStrategy.discard
      case x => (assembly / assemblyMergeStrategy).value(x)
    },
    Compile / run / fork := true,
    Compile / run / mainClass := Some("shiplog.report")
  )

lazy val sparkBridge = (project in file("spark-bridge"))
  .settings(
    scalaVersion := "2.13.18",
    libraryDependencies += "org.apache.spark" %% "spark-sql" % "4.3.0",
    fork := true,
    javaOptions ++= Seq("java.lang", "java.nio", "sun.nio.ch", "java.util",
      "sun.util.calendar", "java.lang.invoke")
      .map(p => s"--add-opens=java.base/$p=ALL-UNNAMED")
  )
