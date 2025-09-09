package com.bbclient.microservice

import akka.actor.ActorSystem
import akka.http.scaladsl.Http
import scala.concurrent.ExecutionContextExecutor

object Main extends App {
  implicit val system: ActorSystem = ActorSystem("ClientServiceSystem")
  implicit val executionContext: ExecutionContextExecutor = system.dispatcher

  val routes = new Routes().route

  val host = "localhost"
  val port = 9000

  Http().newServerAt(host, port).bind(routes).map { binding =>
    println(s"Client service running at http://$host:$port/")
  }.recover {
    case ex => println(s"Failed to bind to $host:$port. Exception: $ex")
  }
}