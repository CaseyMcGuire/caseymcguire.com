import * as React from "react";
import {graphql} from "react-relay";
import {useLazyLoadQuery} from "react-relay/hooks";
import LibraryDocumentChat from "apps/Library/components/chat/LibraryDocumentChat";
import type {AiChatConversation_config$key} from "__generated__/relay/AiChatConversation_config.graphql";
import {LibraryDocumentSavedChatQuery} from "__generated__/relay/LibraryDocumentSavedChatQuery.graphql";

type Props = {
  documentId: string,
  conversationId: string,
  config: AiChatConversation_config$key,
  onNewConversationSaved: (conversationId: string) => void,
}

export default function LibraryDocumentSavedChat(props: Props) {
  const data = useLazyLoadQuery<LibraryDocumentSavedChatQuery>(
    graphql`
      query LibraryDocumentSavedChatQuery($conversationId: ID!) {
        aiConversation(id: $conversationId) {
          ...AiChatConversation_conversation
        }
      }
    `,
    {conversationId: props.conversationId},
  )

  return (
    <LibraryDocumentChat
      documentId={props.documentId}
      config={props.config}
      conversation={data.aiConversation ?? null}
      onNewConversationSaved={props.onNewConversationSaved}
    />
  )
}
