package com.caseymcguiredotcom

import org.springframework.ai.anthropic.AnthropicChatOptions
import org.springframework.ai.chat.messages.AssistantMessage
import org.springframework.ai.chat.messages.ToolResponseMessage
import org.springframework.ai.chat.model.ChatModel
import org.springframework.ai.chat.model.ChatResponse
import org.springframework.ai.chat.model.Generation
import org.springframework.ai.chat.prompt.ChatOptions
import org.springframework.ai.chat.prompt.Prompt
import reactor.core.publisher.Flux

/**
 * A chat model that asks for one tool call, then gives its reply once it has been sent the tool's result.
 */
class ToolCallingFakeChatModel(
  private val toolName: String,
  private val toolInput: String,
  val reply: String = "Answered from the library",
) : ChatModel {

  val prompts = mutableListOf<Prompt>()

  val toolResults: List<String>
    get() = prompts.flatMap { prompt ->
      prompt.instructions.filterIsInstance<ToolResponseMessage>().flatMap { it.responses }.map { it.responseData() }
    }.distinct()

  override fun getOptions(): ChatOptions {
    return AnthropicChatOptions.builder().build()
  }

  override fun call(prompt: Prompt): ChatResponse {
    prompts.add(prompt)
    return buildResponse(prompt)
  }

  override fun stream(prompt: Prompt): Flux<ChatResponse> {
    prompts.add(prompt)
    return Flux.just(buildResponse(prompt))
  }

  private fun buildResponse(prompt: Prompt): ChatResponse {
    val hasToolResult = prompt.instructions.any { it is ToolResponseMessage }
    if (hasToolResult) {
      return ChatResponse(listOf(Generation(AssistantMessage(reply))))
    }

    val toolCall = AssistantMessage.ToolCall("call-1", "function", toolName, toolInput)
    val askForTool = AssistantMessage.builder().content("").toolCalls(listOf(toolCall)).build()

    return ChatResponse(listOf(Generation(askForTool)))
  }
}
