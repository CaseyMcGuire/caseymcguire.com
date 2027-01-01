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
