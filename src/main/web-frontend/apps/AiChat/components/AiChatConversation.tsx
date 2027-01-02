import * as stylex from "@stylexjs/stylex";
import AiChatInput from "apps/AiChat/components/AiChatInput";
import AiChatMessageList from "apps/AiChat/components/AiChatMessageList";
import AiChatStreamingReply from "apps/AiChat/components/AiChatStreamingReply";
import AiChatErrorBanner from "apps/AiChat/components/AiChatErrorBanner";
import type {AiChatConversation_conversation$key} from "__generated__/relay/AiChatConversation_conversation.graphql";
import type {AiChatConversation_config$key} from "__generated__/relay/AiChatConversation_config.graphql";
import {graphql, useFragment} from "react-relay";
import {useSendAiChatMessage} from "apps/AiChat/components/useSendAiChatMessage";
import {useState, useLayoutEffect, useRef} from "react";
import {
  type AiChatModelChoice,
  formatModelSelection,
  resolveModelSelection,
  toAiChatLastUsedModel,
} from "apps/AiChat/components/AiChatModels";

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

type Props = {
  conversation: AiChatConversation_conversation$key | null,
  config: AiChatConversation_config$key,
  documentIds?: string[],
  emptyPrompt?: string,
  onNewConversationSaved: (conversationId: string) => void,
}

export default function AiChatConversation(props: Props) {
  const config = useFragment(
    graphql`
      fragment AiChatConversation_config on AiChatConfig {
        ...AiChatModels_config
        ...AiChatModelPicker_config
      }
    `,
    props.config,
  )
  const conversation = useFragment(
    graphql`
      fragment AiChatConversation_conversation on AiConversation {
        id
        lastUsedModel {
          ...AiChatModels_lastUsedModel
        }
        ...AiChatMessageList_conversation
      }
    `,
    props.conversation,
  )

  const [modelChoice, setModelChoice] = useState<AiChatModelChoice | null>(null)
  const lastUsedModel = conversation?.lastUsedModel == null ? null : toAiChatLastUsedModel(conversation.lastUsedModel)
  const modelSelection = resolveModelSelection(config, modelChoice ?? lastUsedModel)
  const messagesContainerRef = useRef<HTMLDivElement>(null)

  const {isInFlight, streaming, errorMessage, sendMessage} = useSendAiChatMessage({
    conversationId: conversation?.id,
    documentIds: props.documentIds,
    modelSelection,
    onNewConversationSaved: props.onNewConversationSaved,
  })

  useLayoutEffect(() => {
    const messagesContainer = messagesContainerRef.current
    if (messagesContainer == null) {
      return
    }

    messagesContainer.scrollTop = messagesContainer.scrollHeight
  }, [])

  const shouldShowEmptyChatPrompt =
    conversation == null && streaming == null && errorMessage == null && modelSelection != null

  return (
    <div sx={styles.container}>
      <div ref={messagesContainerRef} sx={styles.messagesContainer}>
        {shouldShowEmptyChatPrompt && (
          <h1 sx={styles.emptyPrompt}>{props.emptyPrompt ?? "What's on your mind?"}</h1>
        )}
        <div sx={styles.messages}>
          {conversation != null && <AiChatMessageList conversation={conversation} />}
          {streaming && (
            <AiChatStreamingReply
              streaming={streaming}
              modelMarker={modelSelection == null ? null : formatModelSelection(modelSelection)}
            />
          )}
          {errorMessage && <AiChatErrorBanner message={errorMessage} />}
        </div>
      </div>
      <div sx={styles.inputContainer}>
        {modelSelection == null ? (
          <AiChatErrorBanner message="No AI chat model is available." />
        ) : (
          <AiChatInput
            onSubmit={sendMessage}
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
