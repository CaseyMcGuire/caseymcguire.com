import {graphql, useFragment} from "react-relay";
import {AiChatMessage_message$key} from "__generated__/relay/AiChatMessage_message.graphql";
import AiChatMessageBubble from "apps/AiChat/components/AiChatMessageBubble";
import {describeMessageModel} from "apps/AiChat/components/AiChatMessageModelMarker";

type Props = {
  message: AiChatMessage_message$key,
};

export default function AiChatMessage(props: Props) {
  const data = useFragment(
    graphql`
      fragment AiChatMessage_message on AiMessage {
        role
        content
        model {
          __typename
          ... on ClaudeFable5_2MessageModel {
            claudeFable5_2Effort: effort
          }
          ... on ClaudeOpus5_6MessageModel {
            claudeOpus5_6Effort: effort
          }
          ... on ClaudeSonnet5_6MessageModel {
            claudeSonnet5_6Effort: effort
          }
          ... on ClaudeHaiku5_5MessageModel {
            claudeHaiku5_5Effort: effort
          }
          ... on Gpt6_2SolMessageModel {
            gpt6_2SolEffort: reasoningEffort
          }
          ... on Gpt6_3AstraMessageModel {
            gpt6_3AstraEffort: reasoningEffort
          }
          ... on Gemini4CarbonMessageModel {
            gemini4CarbonEffort: thinkingLevel
          }
          ... on Gemini4NeonMessageModel {
            gemini4NeonEffort: thinkingLevel
          }
          ... on GeminiHeliumMessageModel {
            geminiHeliumEffort: thinkingLevel
          }
        }
      }
    `,
    props.message
  )

  const modelMarker = data.model ? describeMessageModel(data.model) : null

  return <AiChatMessageBubble role={data.role} content={data.content} modelMarker={modelMarker} />
}
