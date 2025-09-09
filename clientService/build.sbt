// Project name
name := "clientService"

// Version of the application
version := "1.0"

// Scala version
scalaVersion := "2.13.12"

// Library dependencies
libraryDependencies ++= Seq(
  "com.typesafe.akka" %% "akka-http" % "10.2.10",
  "com.typesafe.akka" %% "akka-stream" % "2.6.20",
  "com.typesafe.akka" %% "akka-http-spray-json" % "10.2.10", // JSON serialization for Akka HTTP
  "com.typesafe.akka" %% "akka-slf4j" % "2.6.20",           // Logging integration with SLF4J
  "org.slf4j" % "slf4j-api" % "2.0.9",                      // SLF4J API for logging
  "org.slf4j" % "slf4j-log4j12" % "2.0.9",                  // Log4j2 backend for SLF4J
  "io.github.ollama4j" % "ollama4j" % "1.0.79",             // Ollama client library
  "io.spray" %% "spray-json" % "1.3.6",                     // JSON serialization for Spray
  "com.typesafe" % "config" % "1.4.2",                      // Config file support
  "org.scalatest" %% "scalatest" % "3.2.16" % Test ,         // Testing framework
  "com.typesafe.akka" %% "akka-http-testkit" % "10.2.10" % Test,
  "com.typesafe.akka" %% "akka-testkit"       % "2.6.20" % Test,
)

assembly / assemblyMergeStrategy := {
  case PathList("META-INF", "versions", "9", "module-info.class") => MergeStrategy.discard
  case PathList("META-INF", xs @ _*) =>
    xs match {
      case "MANIFEST.MF" :: Nil => MergeStrategy.discard
      case "services" :: _ => MergeStrategy.concat
      case _ => MergeStrategy.discard
    }
  case "reference.conf" => MergeStrategy.concat           // Concatenate reference.conf files
  case x if x.endsWith(".proto") => MergeStrategy.rename  // Rename conflicting .proto files
  case _ => MergeStrategy.first                          // Use the first file for other conflicts
}
// Enable sbt-assembly plugin
enablePlugins(AssemblyPlugin)