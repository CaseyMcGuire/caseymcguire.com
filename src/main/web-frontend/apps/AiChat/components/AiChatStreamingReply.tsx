import AiChatMessageBubble from "apps/AiChat/components/AiChatMessageBubble";
import AiChatThinkingIndicator from "apps/AiChat/components/AiChatThinkingIndicator";
import AiChatThinkingSummary from "apps/AiChat/components/AiChatThinkingSummary";
import type {AiChatStreamingReply as StreamingReply} from "apps/AiChat/components/useSendAiChatMessage";

type Props = {
  streaming: StreamingReply,
  modelMarker: string | null,
}

export default function AiChatStreamingReply(props: Props) {
  const {streaming} = props

  return (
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
            modelMarker={props.modelMarker}
          />
        )}
    </>
  )
}
