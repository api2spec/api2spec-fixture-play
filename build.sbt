name := "api2spec-fixture-play"
version := "0.1.0"
scalaVersion := "3.3.1"

lazy val root = (project in file(".")).enablePlugins(PlayScala)

libraryDependencies ++= Seq(
  guice
)
