package com.bbclient.microservice

import akka.actor.ActorSystem
import org.scalatest.concurrent.ScalaFutures.convertScalaFuture
import org.scalatest.wordspec.AnyWordSpec
import org.scalatest.matchers.should.Matchers

import scala.concurrent.Future
import scala.concurrent.ExecutionContext.Implicits.global

class EC2ServerClientSpec extends AnyWordSpec with Matchers {
  implicit val system: ActorSystem = ActorSystem("TestSystem")

  "EC2ServerClient" should {
    "return a mocked response for a valid query" in {
      // Mocked EC2ServerClient with a basic implementation for testing
      val ec2ServerClient = new EC2ServerClient() {
        override def forwardQueryToServer(query: String): Future[String] = {
          // Simulate a successful server response
          Future.successful(s"Mocked response for query: $query")
        }
      }

      // Test with a sample query
      val result = ec2ServerClient.forwardQueryToServer("Hello").futureValue
      result shouldEqual "Mocked response for query: Hello"
    }
  }
}