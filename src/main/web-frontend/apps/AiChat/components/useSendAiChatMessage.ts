import {useState} from "react";
import {ConnectionHandler, graphql, requestSubscription, useRelayEnvironment} from "react-relay";
import {AI_CHAT_MESSAGES_CONNECTION_KEY} from "apps/AiChat/components/AiChatMessageList";
import type {AiChatModelSelection} from "apps/AiChat/components/AiChatModels";
import {useSendAiChatMessageSubscription} from "__generated__/relay/useSendAiChatMessageSubscription.graphql";

export type AiChatStreamingReply = {
  userText: string,
  thinkingSummary: string,
  assistantText: string,
}

type Options = {
  conversationId?: string,
  documentIds?: string[],
  modelSelection: AiChatModelSelection | null,
  onNewConversationSaved: (conversationId: string) => void,
}

export function useSendAiChatMessage(options: Options) {
  const environment = useRelayEnvironment()
  const [isInFlight, setIsInFlight] = useState(false)
  const [streaming, setStreaming] = useState<AiChatStreamingReply | null>(null)
  const [errorMessage, setErrorMessage] = useState<string | null>(null)

  const sendMessage = (text: string) => {
    const {conversationId, modelSelection} = options

    if (isInFlight || modelSelection == null) {
      return
    }

    setErrorMessage(null)
    setIsInFlight(true)
    setStreaming({userText: text, thinkingSummary: '', assistantText: ''})

    const connections = conversationId
      ? [ConnectionHandler.getConnectionID(conversationId, AI_CHAT_MESSAGES_CONNECTION_KEY)]
      : []

    // Captured across events. Set on Started, used on Complete to report a new conversation.
    let newConversationId: string | null = null

    requestSubscription<useSendAiChatMessageSubscription>(environment, {
      subscription: graphql`
        subscription useSendAiChatMessageSubscription(
          $conversationId: ID,
          $message: String!,
          $model: AiChatModelInput!,
          $documentIds: [ID!],
          $connections: [ID!]!,
        ) {
          sendMessage(conversationId: $conversationId, message: $message, model: $model, documentIds: $documentIds) {
            __typename
            ... on AiMessageStartedEvent {
              conversationId
            }
            ... on AiMessageThinkingChunkEvent {
              delta
            }
            ... on AiMessageChunkEvent {
              delta
            }
            ... on AiMessageCompleteEvent {
              conversationId
              conversation {
                id
                lastUsedModel {
                  ...AiChatModels_lastUsedModel
                }
              }
              userMessageEdge @appendEdge(connections: $connections) {
                cursor
                node {
                  id
                  ...AiChatMessage_message
                }
              }
              assistantMessageEdge @appendEdge(connections: $connections) {
                cursor
                node {
                  id
                  ...AiChatMessage_message
                }
              }
            }
            ... on AiMessageErrorEvent {
              errorCode
              userFacingErrorMessage
            }
          }
        }
      `,
      variables: {
        conversationId: conversationId ?? null,
        message: text,
        model: modelSelection.option.buildInput(modelSelection.effort),
        documentIds: conversationId == null ? options.documentIds ?? null : null,
        connections,
      },
      onNext: (response) => {
        const event = response?.sendMessage
        if (!event) {
          return
        }
        switch (event.__typename) {
          case "AiMessageStartedEvent":
            newConversationId = event.conversationId
            break
          case "AiMessageThinkingChunkEvent":
            setStreaming(prev =>
              prev ? {...prev, thinkingSummary: prev.thinkingSummary + event.delta} : null
            )
            break
          case "AiMessageChunkEvent":
            setStreaming(prev =>
              prev ? {...prev, assistantText: prev.assistantText + event.delta} : null
            )
            break
          case "AiMessageCompleteEvent":
            setStreaming(null)
            setIsInFlight(false)
            // New-conversation path: the subscription was started with no connection to append into,
            // so the @appendEdge above is a no-op. The caller loads the saved conversation instead.
            if (!conversationId && newConversationId) {
              options.onNewConversationSaved(newConversationId)
            }
            break
          case "AiMessageErrorEvent":
            setStreaming(null)
            setIsInFlight(false)
            setErrorMessage(event.userFacingErrorMessage)
            break
        }
      },
      onError: (error) => {
        setStreaming(null)
        setIsInFlight(false)
        setErrorMessage("Something went wrong. Please try again.")
        console.error(error)
      },
    })
  }

  return {isInFlight, streaming, errorMessage, sendMessage}
}
