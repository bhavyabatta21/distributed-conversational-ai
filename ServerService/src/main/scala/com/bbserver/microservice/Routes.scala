package com.bbserver.microservice

import akka.actor.ActorSystem
import akka.event.Logging
import akka.http.scaladsl.server.Directives._
import akka.http.scaladsl.model.StatusCodes
import akka.http.scaladsl.server.Route
import spray.json.{DefaultJsonProtocol, RootJsonFormat}
import akka.http.scaladsl.marshallers.sprayjson.SprayJsonSupport._
import scala.concurrent.{ExecutionContext, Future}
import scala.util.{Failure, Success}
import message.{GenerateRequest, GenerateResponse}
import spray.json._

// JSON serialization/deserialization
final case class InputRequest(query: String)
final case class ServerResponse(response: String)

trait JsonSupport extends DefaultJsonProtocol {
  implicit val inputRequestFormat: RootJsonFormat[InputRequest] = jsonFormat1(InputRequest)
  implicit val serverResponseFormat: RootJsonFormat[ServerResponse] = jsonFormat1(ServerResponse)
}

class Routes()(implicit system: ActorSystem, executionContext: ExecutionContext) extends JsonSupport {
  private val logger = Logging(system, getClass)
  private val awsClient = new AWSClient()

  val route: Route =
    path("process") {
      post {
        entity(as[InputRequest]) { inputRequest =>
          val query = inputRequest.query
          logger.info(s"Processing query: $query")

          val lambdaResponseFuture: Future[GenerateResponse] = awsClient.invokeLambda(query)

          // Use onComplete to handle Future result
          onComplete(lambdaResponseFuture) {
            case Success(lambdaResponse) =>
              logger.info(s"Lambda Response: $lambdaResponse") // Print the response
              // If lambdaResponse is a case class and JSON library is configured

              // Or if you don't use JSON libraries, just print fields manually:
              logger.info(s"Lambda Response Structure: response=${lambdaResponse.response}")

              val response = ServerResponse(lambdaResponse.response)
              complete(response)

            case Failure(ex) =>
              logger.error(s"Failed to process query: ${ex.getMessage}")
              complete(StatusCodes.InternalServerError, s"Error processing query: ${ex.getMessage}")
          }
        }
      }
    }
//  val route: Route =
//    path("process") {
//      post {
//        entity(as[InputRequest]) { inputRequest =>
//          val query = inputRequest.query
//          logger.info(s"Processing query: $query")
//
//          val lambdaResponseFuture: Future[GenerateResponse] = awsClient.invokeLambda(query)
//
//          // Use onComplete to handle Future result
//          onComplete(lambdaResponseFuture) {
//            case Success(lambdaResponse) =>
//              val response = ServerResponse(lambdaResponse.response)
//              complete(response)
//
//            case Failure(ex) =>
//              logger.error(s"Failed to process query: ${ex.getMessage}")
//              complete(StatusCodes.InternalServerError, s"Error processing query: ${ex.getMessage}")
//          }
//        }
//      }
//    }
}