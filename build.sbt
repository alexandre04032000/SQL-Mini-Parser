name := "scala-codespace-project" 
version := "1.0.0"
scalaVersion := "3.3.1"  // Scala 3

libraryDependencies ++= Seq(
  "org.json4s" %% "json4s-native" % "4.0.6",
  "org.json4s" %% "json4s-jackson" % "4.0.6",
  "mysql" % "mysql-connector-java" % "8.0.33",
  "org.scala-lang.modules" %% "scala-parser-combinators" % "2.3.0"
)