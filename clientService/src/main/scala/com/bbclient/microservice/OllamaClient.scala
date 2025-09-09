package com.bbclient.microservice

import akka.actor.ActorSystem
import org.slf4j.{Logger, LoggerFactory}
import io.github.ollama4j.OllamaAPI
import io.github.ollama4j.models.OllamaResult
import io.github.ollama4j.utils.Options

import scala.concurrent.{ExecutionContext, Future}
import java.util.Collections

class OllamaClient()(implicit system: ActorSystem, executionContext: ExecutionContext) {

  private val logger: Logger = LoggerFactory.getLogger(getClass)

  // Load configuration from the actor system's config
  private val config = system.settings.config
  private val ollamaEndpoint = config.getString("ollama.api.endpoint") // Base endpoint
  private val model = config.getString("ollama.api.model")             // Model name
  private val ollamaAPI = new OllamaAPI(ollamaEndpoint)                // Initialize OllamaAPI with endpoint

  // Configure timeout for Ollama API requests
  ollamaAPI.setRequestTimeoutSeconds(500)

  def sendToOllama(prompt: String): Future[String] = Future {
    logger.info(s"Sending prompt to Ollama API: [$prompt] with model [$model]")
    try {
      // Call the Ollama API
      val result: OllamaResult = ollamaAPI.generate(model, prompt, false, new Options(Collections.emptyMap()))
      logger.info(s"Received response from Ollama API: [${result.getResponse}]")
      result.getResponse // Return the API response
    } catch {
      case e: Exception =>
        logger.error(s"Failed to get response from Ollama API: ${e.getMessage}", e)
        "Failed to get response from Ollama"
    }
  }
}