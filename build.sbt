ThisBuild / scalaVersion := "2.12.18"
ThisBuild / organization := "dev.zaidmoen"
ThisBuild / version := "0.1.0"

lazy val root = (project in file(".")).settings(
  name := "nyc-taxi-data-pipeline",
  libraryDependencies ++= Seq(
    "org.apache.spark" %% "spark-sql" % "3.5.6",
    "io.delta" %% "delta-spark" % "3.3.3",
    "org.scalatest" %% "scalatest" % "3.2.19" % Test
  ),
  scalacOptions ++= Seq("-deprecation", "-feature", "-unchecked"),
  Compile / run / fork := true,
  Test / fork := true,
  Test / parallelExecution := false,
  javaOptions ++= Seq(
    "-Xmx2g",
    "--add-opens=java.base/java.lang=ALL-UNNAMED",
    "--add-opens=java.base/java.lang.invoke=ALL-UNNAMED",
    "--add-opens=java.base/java.lang.reflect=ALL-UNNAMED",
    "--add-opens=java.base/java.io=ALL-UNNAMED",
    "--add-opens=java.base/java.net=ALL-UNNAMED",
    "--add-opens=java.base/java.nio=ALL-UNNAMED",
    "--add-opens=java.base/java.util=ALL-UNNAMED",
    "--add-opens=java.base/java.util.concurrent=ALL-UNNAMED",
    "--add-opens=java.base/java.util.concurrent.atomic=ALL-UNNAMED",
    "--add-opens=java.base/sun.nio.ch=ALL-UNNAMED",
    "--add-opens=java.base/sun.nio.cs=ALL-UNNAMED",
    "--add-opens=java.base/sun.security.action=ALL-UNNAMED",
    "--add-opens=java.base/sun.util.calendar=ALL-UNNAMED"
  )
)
