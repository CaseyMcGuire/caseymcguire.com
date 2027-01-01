package com.caseymcguiredotcom.services.aichat

import com.caseymcguiredotcom.lib.copyCurrentSecurityContext
import com.caseymcguiredotcom.mcp.library.LibraryTools
import org.springframework.ai.mcp.annotation.McpTool
import org.springframework.ai.mcp.annotation.method.tool.utils.McpJsonSchemaGenerator
import org.springframework.ai.mcp.annotation.spring.AnnotationProviderUtil
import org.springframework.ai.tool.ToolCallback
import org.springframework.ai.tool.definition.ToolDefinition
import org.springframework.ai.tool.method.MethodToolCallback
import org.springframework.stereotype.Component

/**
 * The tools a chat model can call while it answers: the Library's tools, the same ones an outside
 * chatbot reaches over MCP, called here inside the server.
 *
 * A tool call runs with the permissions of the viewer who sent the message. That is acceptable
 * because every tool here only reads and the chat is open to admins only. Before a tool that
 * writes is added, or the chat opens to other users, tool calls need a viewer of their own that
 * is limited to what both the user and an AI agent are allowed.
 */
@Component
class AiChatTools(
  libraryTools: LibraryTools,
) {
  private val toolCallbacks = buildChatCallbacks(libraryTools)

  fun buildToolsRunningAsCurrentViewer(): List<ToolCallback> {
    val viewerSecurityContext = copyCurrentSecurityContext()

    return toolCallbacks.map {
      ToolCallbackRunningAsViewer(it, viewerSecurityContext)
    }
  }

  /**
   * Turns each of the Library's MCP tools into a tool a chat model can call.
   *
   * The Library's tools are marked with `@McpTool`, which the MCP server reads. The chat client
   * reads a different annotation, `@Tool`, and does not see `@McpTool`. Building the chat's tools
   * from `@McpTool` here lets each tool's name, description and parameters be written once.
   */
  private fun buildChatCallbacks(libraryTools: LibraryTools): List<ToolCallback> {
    return AnnotationProviderUtil.beanMethods(libraryTools)
      .mapNotNull { method ->
        val tool = method.getAnnotation(McpTool::class.java)
          ?: return@mapNotNull null

        val definition = ToolDefinition.builder()
          .name(tool.name.ifBlank { method.name })
          .description(tool.description)
          .inputSchema(McpJsonSchemaGenerator.generateForMethodInput(method))
          .build()

        MethodToolCallback.builder()
          .toolDefinition(definition)
          .toolObject(libraryTools)
          .toolMethod(method)
          .build()
      }
      .sortedBy { it.toolDefinition.name() }
  }
}
