package com.bbclient.microservice

import akka.actor.ActorSystem
import org.scalatest.concurrent.ScalaFutures.convertScalaFuture
import org.scalatest.wordspec.AnyWordSpec
import org.scalatest.matchers.should.Matchers

import scala.concurrent.Future
import scala.concurrent.ExecutionContext.Implicits.global

class OllamaClientSpec extends AnyWordSpec with Matchers {
  implicit val system: ActorSystem = ActorSystem("TestSystem")

  "OllamaClient" should {
    "return a mocked response when given a prompt" in {
      // Mocked OllamaClient with a basic implementation for testing
      val ollamaClient = new OllamaClient() {
        override def sendToOllama(prompt: String): Future[String] = {
          // Simulate a successful response
          Future.successful(s"Mocked response for prompt: $prompt")
        }
      }

      // Test with a sample prompt
      val result = ollamaClient.sendToOllama("Test prompt").futureValue
      result shouldEqual "Mocked response for prompt: Test prompt"
    }
  }
}