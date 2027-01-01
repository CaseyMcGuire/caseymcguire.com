package com.caseymcguiredotcom.services.aichat

import org.springframework.ai.chat.model.ToolContext
import org.springframework.ai.tool.ToolCallback
import org.springframework.ai.tool.definition.ToolDefinition
import org.springframework.ai.tool.metadata.ToolMetadata
import org.springframework.security.core.context.SecurityContext
import org.springframework.security.core.context.SecurityContextHolder

/**
 * Runs a tool as the viewer who sent the chat message. A chat model's tool call can run on a thread
 * that does not carry the viewer's login, and a tool needs it to decide what the viewer may see.
 */
class ToolCallbackRunningAsViewer(
  private val toolCallback: ToolCallback,
  private val viewerSecurityContext: SecurityContext,
) : ToolCallback {

  override fun getToolDefinition(): ToolDefinition {
    return toolCallback.toolDefinition
  }

  override fun getToolMetadata(): ToolMetadata {
    return toolCallback.toolMetadata
  }

  override fun call(toolInput: String): String {
    return runAsViewer { toolCallback.call(toolInput) }
  }

  override fun call(toolInput: String, toolContext: ToolContext?): String {
    return runAsViewer { toolCallback.call(toolInput, toolContext) }
  }

  private fun runAsViewer(callTool: () -> String): String {
    val previousContext = SecurityContextHolder.getContext()
    SecurityContextHolder.setContext(viewerSecurityContext)

    try {
      return callTool()
    } finally {
      SecurityContextHolder.setContext(previousContext)
    }
  }
}
