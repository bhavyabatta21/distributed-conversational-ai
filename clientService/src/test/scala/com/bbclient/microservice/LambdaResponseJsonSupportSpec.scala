package com.bbclient.microservice

import org.scalatest.matchers.should.Matchers
import org.scalatest.wordspec.AnyWordSpec
import spray.json._

class LambdaResponseJsonSupportSpec extends AnyWordSpec with Matchers with LambdaResponseJsonSupport {
  "LambdaResponseJsonSupport" should {
    "serialize and deserialize LambdaResponse correctly" in {
      val chatHistory = Seq(ChatMessage("USER", "Hello"), ChatMessage("SYSTEM", "Hi"))
      val response = LambdaResponse(Some("123"), "Test text", "gen-id", chatHistory, "complete")
      val json = response.toJson.prettyPrint
      val parsed = json.parseJson.convertTo[LambdaResponse]

      parsed shouldEqual response
    }
  }
}