package com.bbclient.microservice

import akka.actor.ActorSystem
import akka.http.scaladsl.Http
import akka.http.scaladsl.model._
import akka.util.ByteString
import spray.json._
import org.slf4j.{Logger, LoggerFactory}

import scala.concurrent.{ExecutionContext, Future}


class EC2ServerClient()(implicit system: ActorSystem, executionContext: ExecutionContext)
  extends LambdaResponseJsonSupport {

  private val logger: Logger = LoggerFactory.getLogger(getClass)

  private val config = system.settings.config
  private val serverEndpoint = config.getString("ec2.api.endpoint") // Server endpoint
  private val timeoutSeconds = config.getInt("ec2.api.timeoutSeconds") // Timeout duration

def forwardQueryToServer(query: String): Future[String] = {
  val payload = JsObject("query" -> JsString(query)).compactPrint
  logger.info(s"Sending query to EC2 server at [$serverEndpoint]: [$query]")

  val httpRequest = HttpRequest(
    method = HttpMethods.POST,
    uri = s"$serverEndpoint/process",
    entity = HttpEntity(ContentTypes.`application/json`, payload)
  )

  // Handling the server response
  Http().singleRequest(httpRequest).flatMap { response =>
    response.entity.dataBytes.runFold(ByteString.empty)(_ ++ _).map { body =>
      val responseString = body.utf8String
      if (response.status.isSuccess()) { // Check if the HTTP status is 2xx
        responseString
      } else {
        logger.error(s"Server returned error status [${response.status}]: $responseString")
        // Return a formatted error message
        JsObject("error" -> JsString(s"Server error: ${response.status.intValue()} - $responseString")).compactPrint
      }
    }
  }.recover {
    case e: Exception =>
      logger.error(s"Failed to communicate with EC2 server: ${e.getMessage}", e)
      "Can not connect!"
  }
}
}