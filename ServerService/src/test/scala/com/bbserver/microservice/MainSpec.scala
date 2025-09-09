package com.bbserver.microservice

import akka.actor.ActorSystem
import akka.http.scaladsl.Http
import org.scalatest.matchers.should.Matchers
import org.scalatest.wordspec.AnyWordSpec
import scala.concurrent.ExecutionContext.Implicits.global
import scala.util.{Failure, Success}

class MainSpec extends AnyWordSpec with Matchers {
  implicit val system: ActorSystem = ActorSystem("TestSystem")

  "Main" should {
    "start the server successfully" in {
      val mockRoutes = new Routes().route
      val bindingFuture = Http().newServerAt("localhost", 8081).bind(mockRoutes)

      bindingFuture.onComplete {
        case Success(binding) =>
          binding.localAddress.getPort shouldEqual 8081
          binding.unbind() // Unbind immediately to avoid conflicts
        case Failure(ex) =>
          fail(s"Server failed to start: ${ex.getMessage}")
      }
    }
  }
}