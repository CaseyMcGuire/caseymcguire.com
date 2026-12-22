package com.caseymcguiredotcom

import org.springframework.ai.chat.messages.AssistantMessage
import org.springframework.ai.chat.model.ChatModel
import org.springframework.ai.chat.model.ChatResponse
import org.springframework.ai.chat.model.Generation
import org.springframework.ai.chat.prompt.ChatOptions
import org.springframework.ai.chat.prompt.Prompt
import reactor.core.publisher.Flux
import java.time.Duration

class FakeChatModel(
  private val replyChunks: List<String> = listOf("Hello", " there"),
  private val defaultOptions: ChatOptions = ChatOptions.builder().build(),
) : ChatModel {

  val reply: String = replyChunks.joinToString("")

  val prompts = mutableListOf<Prompt>()

  override fun getOptions(): ChatOptions {
    return defaultOptions
  }

  override fun call(prompt: Prompt): ChatResponse {
    prompts.add(prompt)
    return buildResponse(reply)
  }

  override fun stream(prompt: Prompt): Flux<ChatResponse> {
    prompts.add(prompt)
    return Flux.fromIterable(replyChunks)
      .delayElements(Duration.ofMillis(10))
      .map { buildResponse(it) }
  }

  private fun buildResponse(text: String): ChatResponse {
    return ChatResponse(listOf(Generation(AssistantMessage(text))))
  }
}
