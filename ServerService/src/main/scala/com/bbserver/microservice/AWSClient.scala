package com.bbserver.microservice

import akka.actor.ActorSystem
import akka.http.scaladsl.Http
import akka.http.scaladsl.model._
import akka.util.ByteString
import com.typesafe.config.ConfigFactory
import message.{GenerateRequest, GenerateResponse}
import org.slf4j.{Logger, LoggerFactory}

import scala.concurrent.{ExecutionContext, Future}
import akka.pattern.after

import scala.concurrent.duration.DurationInt

class AWSClient()(implicit system: ActorSystem, executionContext: ExecutionContext) {
  private val logger: Logger = LoggerFactory.getLogger(getClass)
  private val config = ConfigFactory.load()
  private val apiGatewayEndpoint: String = config.getString("aws.apiGateway.endpoint")

  logger.info(s"Using AWS API Gateway endpoint: $apiGatewayEndpoint")

  def invokeLambda(query: String): Future[GenerateResponse] = {
    val request = GenerateRequest(query = query)
    val requestBytes = request.toByteArray
    val httpRequest = HttpRequest(
      method = HttpMethods.POST,
      uri = apiGatewayEndpoint,
      entity = HttpEntity(ContentTypes.`application/octet-stream`, requestBytes)
    )

    val timeoutDuration = 100.seconds
    val httpRequestFuture = Http().singleRequest(httpRequest)

    val timeoutFuture = after(timeoutDuration, system.scheduler)(
      Future.failed(new RuntimeException("AWS Lambda invocation timed out"))
    )

    Future.firstCompletedOf(Seq(httpRequestFuture, timeoutFuture)).flatMap { response =>
      if (response.status.isSuccess()) {
        response.entity.dataBytes.runFold(ByteString.empty)(_ ++ _).map { body =>
          val responseMessage = GenerateResponse.parseFrom(body.toArray)
          logger.info(s"Received response from AWS Lambda: ${responseMessage.toString}")
          responseMessage
        }
      } else {
        response.entity.dataBytes.runFold(ByteString.empty)(_ ++ _).map { body =>
          val errorMessage = body.utf8String
          logger.error(s"Error from AWS API Gateway: ${response.status}, Body: $errorMessage")
          throw new RuntimeException(s"AWS API Gateway error: ${response.status}, $errorMessage")
        }
      }
    }.recover {
      case ex: Exception =>
        logger.error(s"Error invoking AWS Lambda: ${ex.getMessage}", ex)
        GenerateResponse(response = "Error from server")
    }
  }
}