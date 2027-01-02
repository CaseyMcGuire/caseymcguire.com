import * as React from "react";
import * as stylex from "@stylexjs/stylex";
import AiChatConversation from "apps/AiChat/components/AiChatConversation";
import type {AiChatConversation_config$key} from "__generated__/relay/AiChatConversation_config.graphql";
import type {AiChatConversation_conversation$key} from "__generated__/relay/AiChatConversation_conversation.graphql";

const styles = stylex.create({
  chat: {
    flexGrow: 1,
    minHeight: 0,
    paddingHorizontal: 12,
  },
});

type Props = {
  documentId: string,
  config: AiChatConversation_config$key,
  conversation: AiChatConversation_conversation$key | null,
  onNewConversationSaved: (conversationId: string) => void,
}

export default function LibraryDocumentChat(props: Props) {
  return (
    <div sx={styles.chat}>
      <AiChatConversation
        conversation={props.conversation}
        config={props.config}
        documentIds={[props.documentId]}
        emptyPrompt="Ask about this document."
        onNewConversationSaved={props.onNewConversationSaved}
      />
    </div>
  )
}
