package com.bbclient.microservice

import akka.actor.ActorSystem
import akka.http.scaladsl.model._
import akka.http.scaladsl.server.Directives._
import akka.http.scaladsl.server.Route
import akka.http.scaladsl.testkit.ScalatestRouteTest
import org.scalatest.matchers.should.Matchers
import org.scalatest.wordspec.AnyWordSpec
import spray.json._

class RoutesSpec extends AnyWordSpec with Matchers with ScalatestRouteTest {
  // Mock Route for testing
  val mockRoute: Route = path("conversation") {
    post {
      entity(as[String]) { _ =>
        complete(HttpResponse(StatusCodes.OK, entity = "Mocked USER response"))
      }
    }
  }

  "Routes" should {
    "respond with a mocked response for POST /conversation" in {
      val requestPayload = JsObject("query" -> JsString("Hello")).compactPrint

      Post("/conversation", HttpEntity(ContentTypes.`application/json`, requestPayload)) ~> mockRoute ~> check {
        status shouldEqual StatusCodes.OK
        responseAs[String] shouldEqual "Mocked USER response"
      }
    }
  }
}