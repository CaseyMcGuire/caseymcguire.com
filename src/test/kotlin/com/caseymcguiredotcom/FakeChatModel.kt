package com.caseymcguiredotcom

import org.springframework.ai.chat.messages.AssistantMessage
import org.springframework.ai.chat.messages.part.ReasoningPart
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
  private val thinkingChunks: List<String> = emptyList(),
) : ChatModel {

  val reply: String = replyChunks.joinToString("")

  val prompts = mutableListOf<Prompt>()

  override fun getOptions(): ChatOptions {
    return defaultOptions
  }

  override fun call(prompt: Prompt): ChatResponse {
    prompts.add(prompt)

    val message = AssistantMessage.builder()
      .content(reply)
      .reasoning(thinkingChunks.map { ReasoningPart.of(it) })
      .build()

    return ChatResponse(listOf(Generation(message)))
  }

  override fun stream(prompt: Prompt): Flux<ChatResponse> {
    prompts.add(prompt)
    val thinking = thinkingChunks.map { buildThinkingResponse(it) }
    val reply = replyChunks.map { buildResponse(it) }

    return Flux.fromIterable(thinking + reply)
      .delayElements(Duration.ofMillis(10))
  }

  private fun buildThinkingResponse(thinking: String): ChatResponse {
    val message = AssistantMessage.builder().reasoning(ReasoningPart.of(thinking)).build()

    return ChatResponse(listOf(Generation(message)))
  }

  private fun buildResponse(text: String): ChatResponse {
    return ChatResponse(listOf(Generation(AssistantMessage(text))))
  }
}
