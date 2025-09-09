

ThisBuild / version := "1.0"
ThisBuild / scalaVersion := "2.13.14"

lazy val scalapbVersion = "0.11.13"  // Define ScalaPB version

lazy val root = (project in file("."))
  .settings(
    name := "ServerService",
    libraryDependencies ++= Seq(
      "com.google.protobuf" % "protobuf-java" % "3.24.0",
      "io.grpc" % "grpc-netty" % "1.58.0", // Optional for GRPC
      "software.amazon.awssdk" % "lambda" % "2.20.66",

      // AWS Lambda dependencies
      "com.amazonaws" % "aws-lambda-java-core" % "1.2.2",
      "com.amazonaws" % "aws-lambda-java-events" % "3.12.0",
      // AWS SDK v2 dependencies
      "software.amazon.awssdk" % "bedrock" % "2.25.27",
      "software.amazon.awssdk" % "aws-core" % "2.25.27",
      // ScalaPB dependencies for Protobuf and gRPC
      "com.thesamet.scalapb" %% "compilerplugin" % "0.11.3",
      "com.thesamet.scalapb" %% "scalapb-runtime" % scalapbVersion % "protobuf",
      "com.thesamet.scalapb" %% "scalapb-runtime-grpc" % scalapbVersion,
      "com.thesamet.scalapb" %% "scalapb-runtime" % "0.11.14",  // For runtime
      "com.thesamet.scalapb" %% "scalapb-json4s" % "0.11.1",
      // Akka dependencies for streaming and HTTP
      "com.typesafe.akka" %% "akka-stream" % "2.8.6",
      "com.typesafe.akka" %% "akka-http-testkit" % "10.5.3" % Test,
      "com.typesafe.akka" %% "akka-http-spray-json" % "10.5.3",
      // JSON processing
      "com.typesafe.play" %% "play-json" % "2.10.6",
      // Logging dependencies
      "org.slf4j" % "slf4j-api" % "2.0.16",
      "org.slf4j" % "slf4j-simple" % "2.0.16",
      "ch.qos.logback" % "logback-classic" % "1.5.6",
      // Configuration management
      "com.typesafe" % "config" % "1.4.3",
      // Scala testing dependencies
      "org.scalatest" %% "scalatest" % "3.2.19" % Test,
      "org.scalatestplus" %% "scalatestplus-mockito" % "1.0.0-M2" % Test,
      "org.mockito" %% "mockito-scala" % "1.17.37" % Test
    ),
    dependencyOverrides += "com.google.protobuf" % "protoc" % "3.21.7",
    resolvers ++= Seq(
      "Maven Central" at "https://repo1.maven.org/maven2/",
    ),
    // Set the Protoc version to 28.3
    Compile / PB.protocVersion := "3.21.7",

    // Set up Protobuf generation target for ScalaPB
    Compile / PB.targets := Seq(
      scalapb.gen() -> (Compile / sourceManaged).value / "protobuf"
    ),

    // sbt-assembly settings for creating a fat jar
    assembly / assemblyMergeStrategy := {
      case PathList("META-INF", xs @ _*) =>
        xs match {
          case "MANIFEST.MF" :: Nil => MergeStrategy.discard
          case "services" :: _ => MergeStrategy.concat
          case _ => MergeStrategy.discard
        }
      case "reference.conf" => MergeStrategy.concat
      case x if x.endsWith(".proto") => MergeStrategy.rename
      case _ => MergeStrategy.first
    }
  )

// Enable the ProtocPlugin for ScalaPB
enablePlugins(ProtocPlugin)