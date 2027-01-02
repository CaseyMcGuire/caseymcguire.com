import * as stylex from "@stylexjs/stylex";
import {graphql, useFragment} from "react-relay";
import {AiChatMessageList_conversation$key} from "__generated__/relay/AiChatMessageList_conversation.graphql";
import AiChatMessage from "apps/AiChat/components/AiChatMessage";

// Must match the @connection(key: ...) value below; Relay reads that literal at compile time.
export const AI_CHAT_MESSAGES_CONNECTION_KEY = "AiChatMessageList_messages"

type Props = {
  conversation: AiChatMessageList_conversation$key,
}


export default function AiChatMessageList(props: Props) {
  const conversation = useFragment(
    graphql`
      fragment AiChatMessageList_conversation on AiConversation
      @argumentDefinitions(
        first: { type: "Int", defaultValue: 50 }
        after: { type: "String" }
      )
      {
        messages(first: $first, after: $after) @connection(key: "AiChatMessageList_messages") {
          edges {
            node {
              id
              ...AiChatMessage_message
            }
          }
        }
      }
    `,
    props.conversation
  )

  return (
    <div>
      {
        conversation.messages?.edges?.map(edge => (
          edge?.node ? <AiChatMessage key={edge.node.id} message={edge.node} /> : null
        ))
      }
    </div>
  )
}
