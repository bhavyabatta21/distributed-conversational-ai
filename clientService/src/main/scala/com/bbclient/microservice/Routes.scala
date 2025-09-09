package com.bbclient.microservice

import akka.actor.ActorSystem
import akka.http.scaladsl.server.Directives._
import akka.http.scaladsl.server.Route
import akka.event.Logging
import akka.http.scaladsl.marshallers.sprayjson.SprayJsonSupport._
import spray.json._
import scala.concurrent.{ExecutionContext, Future}
import java.nio.file.{Files, Paths, StandardOpenOption}
import scala.concurrent.duration._
import java.util.concurrent.TimeoutException

// Define case class for Input Request
final case class InputRequest(query: String)

// JSON format support
trait JsonSupport extends DefaultJsonProtocol {
  implicit val inputRequestFormat: RootJsonFormat[InputRequest] = jsonFormat1(InputRequest)
}

class Routes()(implicit system: ActorSystem, executionContext: ExecutionContext)
  extends JsonSupport with LambdaResponseJsonSupport {

  private val logger = Logging(system, getClass)
  private val ollamaClient = new OllamaClient()
  private val serverClient = new EC2ServerClient()
  private val conversationLogPath = "conversation.txt"

  val route: Route = path("conversation") {
    post {
      entity(as[InputRequest]) { input =>
        val userQuery = input.query
        logger.info(s"Starting conversation with query: $userQuery")
        logConversation("USER", userQuery)

        val startTime = System.currentTimeMillis()
        val timeLimitMillis = 2 * 60 * 1000 // 10 minutes

        // Begin the conversation loop
        val resultFuture = continueConversation(userQuery, startTime, timeLimitMillis)
        complete("Conversation started, check the logs!")
      }
    }
  }

  private def continueConversation(
                                    currentQuery: String,
                                    startTime: Long,
                                    timeLimitMillis: Long
                                  ): Future[String] = {
    if (System.currentTimeMillis() - startTime < timeLimitMillis) {
      // Step 1: Send the current query to the EC2 server
      val serverResponseFuture = withTimeout(serverClient.forwardQueryToServer(currentQuery), 60.seconds).recover {
        case ex: TimeoutException =>
          logger.error(s"Server invocation timed out: $ex")
          "Server invocation timed out"
        case ex =>
          logger.error("Failed to get response from server", ex)
          "Server invocation failed"
      }

      serverResponseFuture.flatMap { serverResponse =>
        serverResponseFuture.flatMap { serverResponse =>
          try {
            // Extract the inner JSON from the "response" field
            val wrappedResponse = serverResponse.parseJson.asJsObject
            val actualResponseString = wrappedResponse.fields("response").convertTo[String]
            val lambdaResponse = actualResponseString.parseJson.convertTo[LambdaResponse] // Parse the actual JSON

            logger.info(s"EC2 SERVER RESPONSE: ${lambdaResponse.text}")
            logConversation("SERVER", lambdaResponse.text)

            // Step 2: Send the server response to Ollama
            val ollamaResponseFuture = withTimeout(ollamaClient.sendToOllama(lambdaResponse.text), 90.seconds).recover {
              case ex: TimeoutException =>
                logger.error(s"Ollama invocation timed out: $ex")
                "Ollama invocation timed out"
              case ex =>
                logger.error("Failed to get response from Ollama", ex)
                "Ollama invocation failed"
            }

            ollamaResponseFuture.flatMap { ollamaResponse =>
              logger.info(s"OLLAMA RESPONSE: $ollamaResponse")
              logConversation("OLLAMA", ollamaResponse)

              // Recursive call to continue the conversation loop
              continueConversation(ollamaResponse, startTime, timeLimitMillis)
            }
          } catch {
            case ex: DeserializationException =>
              logger.error(s"Failed to parse EC2 server response: $serverResponse. Error: ${ex.getMessage}")
              Future.successful("Invalid server response.")
          }
        }
      }
    } else {
      val endMessage = "Conversation ended: 10-minute time limit reached."
      logger.info(endMessage)
      logConversation("SYSTEM", endMessage)
      Future.successful(endMessage)
    }
  }

   def logConversation(role: String, message: String): Unit = {
    val logEntry = s"$role: $message\n"
    try {
      Files.write(
        Paths.get(conversationLogPath),
        logEntry.getBytes,
        StandardOpenOption.CREATE,
        StandardOpenOption.APPEND
      )
    } catch {
      case e: Exception =>
        logger.error(s"Error writing to log file: $conversationLogPath", e)
    }
  }

  private def withTimeout[T](future: Future[T], timeout: FiniteDuration)(implicit system: ActorSystem): Future[T] = {
    val timeoutFuture = akka.pattern.after(timeout, system.scheduler)(Future.failed(new TimeoutException("Operation timed out")))
    Future.firstCompletedOf(Seq(future, timeoutFuture))
  }
}