# Scala from Zero: scala-from-zero

[![ci](https://github.com/oddlyyogi/scala-from-zero/actions/workflows/ci.yml/badge.svg)](https://github.com/oddlyyogi/scala-from-zero/actions/workflows/ci.yml)

The code for the **Scala** video course, in Scala 3. One project, **ShipLog**, a parcel shipment tracker, grows chapter by
chapter: a script that counts lines in a CSV file becomes a typed domain model with enums, case classes and a state machine,
then gains collection-based statistics, traits for several carrier formats, errors as values, opaque types and type classes,
concurrent polling with Futures and cats-effect, an http4s web service, a Java library and a Spark job, and finally tests,
property tests, formatting, a fat jar and CI.

The root of this repository is the latest finished project. Each chapter's finished project is in [`chapters/`](chapters).
Chapters 1 and 2 are Scala CLI projects; from chapter 3 on, each chapter is an sbt build.

| # | Chapter | Folder |
|---|---------|--------|
| 1 | Scala Without the Java Ceremony | [chapters/01-scala-without-the-java-ceremony](chapters/01-scala-without-the-java-ceremony) |
| 2 | Make Impossible States Impossible | [chapters/02-make-impossible-states-impossible](chapters/02-make-impossible-states-impossible) |
| 3 | Collections Do the Heavy Lifting | [chapters/03-collections-do-the-heavy-lifting](chapters/03-collections-do-the-heavy-lifting) |
| 4 | Stop Copy-Pasting Your Logic | [chapters/04-stop-copy-pasting-your-logic](chapters/04-stop-copy-pasting-your-logic) |
| 5 | One Bad Row Shouldn't Crash Everything | [chapters/05-one-bad-row-shouldnt-crash-everything](chapters/05-one-bad-row-shouldnt-crash-everything) |
| 6 | Never Mix Up IDs and Kilograms | [chapters/06-never-mix-up-ids-and-kilograms](chapters/06-never-mix-up-ids-and-kilograms) |
| 7 | Poll 50 APIs at Once, Safely | [chapters/07-poll-50-apis-at-once-safely](chapters/07-poll-50-apis-at-once-safely) |
| 8 | Serve Live Status Over HTTP | [chapters/08-serve-live-status-over-http](chapters/08-serve-live-status-over-http) |
| 9 | Reuse Java, Scale With Spark | [chapters/09-reuse-java-scale-with-spark](chapters/09-reuse-java-scale-with-spark) |
| 10 | Ship It Without Breaking It | [chapters/10-ship-it-without-breaking-it](chapters/10-ship-it-without-breaking-it) |

## Run it

```bash
sbt "run data/shipments.csv"          # the report
sbt "runMain shiplog.Server"          # the web service on localhost:8080 (SHIPLOG_PORT changes the port)
sbt test                              # munit, munit-cats-effect and ScalaCheck tests
sbt assembly                          # a runnable fat jar: java -jar target/scala-3.9.0/shiplog-assembly-0.1.0-SNAPSHOT.jar
sbt "runMain shiplog.generate 1000000" && sbt "sparkBridge/run"   # three million events through Spark
```

Chapters 1 and 2: `scala run shiplog -- data/shipments.csv` with Scala CLI.

## Versions

Scala 3.9.0 (LTS), Scala 2.13.18 (Spark subproject), sbt 1.13.1, Scala CLI 1.19.0, cats-effect 3.7.1, http4s 0.23.39,
circe 0.14.17, Logback 1.6.8, Spark 4.3.0, munit 1.3.6, munit-cats-effect 2.2.1, munit-scalacheck 1.3.1, scalafmt 3.11.5,
sbt-assembly 2.5.0, JDK 21.

## License

MIT
