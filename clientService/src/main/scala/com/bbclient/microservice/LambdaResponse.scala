package com.bbclient.microservice

import spray.json.{DefaultJsonProtocol, RootJsonFormat}

// Define case class for individual chat messages
final case class ChatMessage(role: String, message: String)

// Define case class for the full Lambda response
final case class LambdaResponse(
                                 response_id: Option[String],
                                 text: String,
                                 generation_id: String,
                                 chat_history: Seq[ChatMessage],
                                 finish_reason: String
                               )

// JSON format support for LambdaResponse
trait LambdaResponseJsonSupport extends DefaultJsonProtocol {
  implicit val chatMessageFormat: RootJsonFormat[ChatMessage] = jsonFormat2(ChatMessage)
  implicit val lambdaResponseFormat: RootJsonFormat[LambdaResponse] = jsonFormat5(LambdaResponse)
}