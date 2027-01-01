import {useSpaNavigate} from "@spa-kit/react-router";
import * as stylex from "@stylexjs/stylex";
import AiChatInput from "apps/AiChat/components/AiChatInput";
import AiChatMessageList, {AI_CHAT_MESSAGES_CONNECTION_KEY} from "apps/AiChat/components/AiChatMessageList";
import AiChatMessageBubble from "apps/AiChat/components/AiChatMessageBubble";
import AiChatErrorBanner from "apps/AiChat/components/AiChatErrorBanner";
import AiChatThinkingIndicator from "apps/AiChat/components/AiChatThinkingIndicator";
import AiChatThinkingSummary from "apps/AiChat/components/AiChatThinkingSummary";
import {AiChatMessageList_query$key} from "__generated__/relay/AiChatMessageList_query.graphql";
import type {AiChatConversation_config$key} from "__generated__/relay/AiChatConversation_config.graphql";
import {ConnectionHandler, graphql, requestSubscription, useFragment, useRelayEnvironment} from "react-relay";
import {AiChatConversationSendMessageSubscription} from "__generated__/relay/AiChatConversationSendMessageSubscription.graphql";
import {useState, useLayoutEffect, useRef} from "react";
import {
  type AiChatLastUsedModel,
  type AiChatModelChoice,
  formatModelSelection,
  resolveModelSelection,
} from "apps/AiChat/components/AiChatModels";

import {AIChatRoutes} from "__generated__/routes/AIChatRoutes";

const styles = stylex.create({
  container: {
    display: 'flex',
    flexDirection: 'column',
    height: '100%',
  },
  messagesContainer: {
    display: 'flex',
    justifyContent: 'flex-start',
    alignItems: 'center',
    flexDirection: 'column',
    flexGrow: 1,
    overflowY: 'auto',
    // minHeight: 0 is required so this flex child can shrink below its content
    // size and let overflow scrolling kick in instead of growing the parent.
    minHeight: 0,
  },
  messages: {
    maxWidth: '700px',
    width: '100%',
  },
  emptyPrompt: {
    marginBlock: 'auto',
    fontSize: 20,
    color: '#525252',
    textAlign: 'center',
  },
  inputContainer: {
    display: 'flex',
    justifyContent: 'center',
    alignItems: 'center',
    borderTopStyle: 'solid',
    borderTopWidth: 1,
    borderTopColor: '#E5E5E5',
    padding: 16,
    flexShrink: 0,
  },
})

type StreamingState = {
  userText: string,
  thinkingSummary: string,
  assistantText: string,
}

type Props = {
  conversationId?: string,
  query: AiChatMessageList_query$key | null,
  config: AiChatConversation_config$key,
  lastUsedModel: AiChatLastUsedModel | null,
}

export default function AiChatConversation(props: Props) {
  const config = useFragment(
    graphql`
      fragment AiChatConversation_config on AiChatConfig {
        defaultModel
        modelGroups {
          provider
          models {
            model
            ...AiChatModels_option
          }
        }
        ...AiChatModelPicker_config
      }
    `,
    props.config,
  )
  const environment = useRelayEnvironment()
  const navigate = useSpaNavigate()
  const [isInFlight, setIsInFlight] = useState(false)
  const [streaming, setStreaming] = useState<StreamingState | null>(null)
  const [errorMessage, setErrorMessage] = useState<string | null>(null)
  const [modelChoice, setModelChoice] = useState<AiChatModelChoice | null>(null)
  const modelSelection = resolveModelSelection(config, modelChoice ?? props.lastUsedModel)
  const messagesContainerRef = useRef<HTMLDivElement>(null)

  useLayoutEffect(() => {
    const messagesContainer = messagesContainerRef.current
    if (messagesContainer == null) {
      return
    }

    messagesContainer.scrollTop = messagesContainer.scrollHeight
  }, [])

  const handleSubmit = (text: string) => {
    if (isInFlight || modelSelection == null) {
      return
    }
    setErrorMessage(null)
    setIsInFlight(true)
    setStreaming({userText: text, thinkingSummary: '', assistantText: ''})

    const connections = props.conversationId
      ? [ConnectionHandler.getConnectionID(props.conversationId, AI_CHAT_MESSAGES_CONNECTION_KEY)]
      : []

    // Captured across events. Set on Started, used on Complete to navigate for new conversations.
    let newConversationId: string | null = null

    requestSubscription<AiChatConversationSendMessageSubscription>(environment, {
      subscription: graphql`
        subscription AiChatConversationSendMessageSubscription(
          $conversationId: ID,
          $message: String!,
          $model: AiChatModelInput!,
          $connections: [ID!]!,
        ) {
          sendMessage(conversationId: $conversationId, message: $message, model: $model) {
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
                  ...AiChatPage_lastUsedModel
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
        conversationId: props.conversationId ?? null,
        message: text,
        model: modelSelection.option.buildInput(modelSelection.effort),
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
            // New-conversation path: subscription was started with no connection to append into,
            // so the @appendEdge above is a no-op. Navigate so the page re-queries and pulls in
            // both persisted messages.
            if (!props.conversationId && newConversationId) {
              navigate(AIChatRoutes.ViewChat({ conversationId: newConversationId }))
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

  const shouldShowEmptyChatPrompt =
    props.conversationId == null && streaming == null && errorMessage == null && modelSelection != null

  return (
    <div sx={styles.container}>
      <div ref={messagesContainerRef} sx={styles.messagesContainer}>
        {shouldShowEmptyChatPrompt && (
          <h1 sx={styles.emptyPrompt}>What's on your mind?</h1>
        )}
        <div sx={styles.messages}>
          {
            props.conversationId && props.query && <AiChatMessageList query={props.query} />
          }
          {streaming && (
            <>
              <AiChatMessageBubble role="USER" content={streaming.userText} />
              {streaming.assistantText === ''
                ? (
                  <>
                    {streaming.thinkingSummary !== '' && (
                      <AiChatThinkingSummary summary={streaming.thinkingSummary} isInProgress={true} />
                    )}
                    <AiChatThinkingIndicator />
                  </>
                )
                : (
                  <AiChatMessageBubble
                    role="ASSISTANT"
                    content={streaming.assistantText}
                    thinkingSummary={streaming.thinkingSummary}
                    modelMarker={modelSelection == null ? null : formatModelSelection(modelSelection)}
                  />
                )}
            </>
          )}
          {errorMessage && <AiChatErrorBanner message={errorMessage} />}
        </div>
      </div>
      <div sx={styles.inputContainer}>
        {modelSelection == null ? (
          <AiChatErrorBanner message="No AI chat model is available." />
        ) : (
          <AiChatInput
            onSubmit={handleSubmit}
            config={config}
            modelSelection={modelSelection}
            onChangeModelChoice={setModelChoice}
            disabled={isInFlight}
          />
        )}
      </div>
    </div>
  )
}
