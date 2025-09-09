//package com.bbserver.microservice
//
//import akka.actor.ActorSystem
//import akka.http.scaladsl.server.Directives.{complete, path, post}
//import akka.http.scaladsl.testkit.ScalatestRouteTest
//import akka.http.scaladsl.server.Route
//import org.scalatest.matchers.should.Matchers
//import org.scalatest.wordspec.AnyWordSpec
//
//class RoutesSpec extends AnyWordSpec with Matchers with ScalatestRouteTest {
//
//  // Initialize ActorSystem explicitly
//  override implicit val system: ActorSystem = ActorSystem("TestSystem")
//
//  // Fake route for testing
//  val fakeRoutes: Route = path("process") {
//    post {
//      complete("Fake Response")
//    }
//  }
//
//  "Routes" should {
//    "respond to POST /process with a fake response" in {
//      // Simulate POST request
//      Post("/process") ~> fakeRoutes ~> check {
//        status.intValue() shouldEqual 200
//        responseAs[String] shouldEqual "Fake Response"
//      }
//    }
//  }
//}