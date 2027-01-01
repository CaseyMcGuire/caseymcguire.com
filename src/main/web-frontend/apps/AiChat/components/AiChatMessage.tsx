import {graphql, useFragment} from "react-relay";
import {AiChatMessage_message$key} from "__generated__/relay/AiChatMessage_message.graphql";
import AiChatMessageBubble from "apps/AiChat/components/AiChatMessageBubble";
import {formatModelMarker} from "apps/AiChat/components/AiChatModels";

type Props = {
  message: AiChatMessage_message$key,
};

export default function AiChatMessage(props: Props) {
  const data = useFragment(
    graphql`
      fragment AiChatMessage_message on AiMessage {
        role
        content
        thinkingSummary
        model {
          label
          effortLabel
        }
      }
    `,
    props.message
  )

  const modelMarker = data.model ? formatModelMarker(data.model.label, data.model.effortLabel) : null

  return (
    <AiChatMessageBubble
      role={data.role}
      content={data.content}
      thinkingSummary={data.thinkingSummary}
      modelMarker={modelMarker}
    />
  )
}
