package com.bbclient.microservice

import akka.http.scaladsl.model._
import akka.http.scaladsl.server.Directives._
import akka.http.scaladsl.testkit.ScalatestRouteTest
import org.scalatest.matchers.should.Matchers
import org.scalatest.wordspec.AnyWordSpec

class ClientIntegrationSpec extends AnyWordSpec with Matchers with ScalatestRouteTest {

  "Client Service" should {

    "handle a POST request to /conversation with mocked response" in {
      // Mock route to simulate response
      val mockRoutes = path("conversation") {
        post {
          complete(HttpResponse(StatusCodes.OK, entity = "Mock response"))
        }
      }

      val payload = """{ "query": "Hello, this is a test query" }"""

      // Test the mock route
      Post("/conversation", HttpEntity(ContentTypes.`application/json`, payload)) ~> mockRoutes ~> check {
        status shouldEqual StatusCodes.OK
        responseAs[String] shouldEqual "Mock response"
      }
    }
  }
}