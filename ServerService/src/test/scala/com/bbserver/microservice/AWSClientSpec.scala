package com.bbserver.microservice

import akka.actor.ActorSystem
import akka.http.scaladsl.model.StatusCodes
import akka.http.scaladsl.testkit.ScalatestRouteTest
import org.scalatest.concurrent.ScalaFutures
import org.scalatest.matchers.should.Matchers
import org.scalatest.wordspec.AnyWordSpec
import org.mockito.Mockito._
import org.mockito.ArgumentMatchers.any
import scala.concurrent.Future
import message.{GenerateRequest, GenerateResponse}

class AWSClientSpec extends AnyWordSpec with Matchers with ScalaFutures {
  implicit val system: ActorSystem = ActorSystem("TestSystem")

  "AWSClient" should {
    "return a mocked response when invoking Lambda" in {
      // Mock the AWSClient
      val mockAWSClient = mock(classOf[AWSClient])
      when(mockAWSClient.invokeLambda(any[String]))
        .thenReturn(Future.successful(GenerateResponse(response = "Mocked Lambda Response")))

      // Test invocation
      val result = mockAWSClient.invokeLambda("Test query").futureValue

      // Assert the mocked response
      result.response shouldEqual "Mocked Lambda Response"
    }
  }
}