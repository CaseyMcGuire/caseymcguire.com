import * as React from "react";
import * as stylex from "@stylexjs/stylex";
import {graphql, useFragment} from "react-relay";
import LibraryDocumentChat from "apps/Library/components/chat/LibraryDocumentChat";
import LibraryDocumentChatHistory from "apps/Library/components/chat/LibraryDocumentChatHistory";
import LibraryDocumentSavedChat from "apps/Library/components/chat/LibraryDocumentSavedChat";
import type {AiChatConversation_config$key} from "__generated__/relay/AiChatConversation_config.graphql";
import type {LibraryDocumentChatPanelView_response$key} from "__generated__/relay/LibraryDocumentChatPanelView_response.graphql";

const styles = stylex.create({
  message: {
    padding: 12,
    fontSize: 14,
    color: '#525252',
  },
});

type OpenChat = {
  type: 'chat',
  conversationId: string,
}

export type PanelView = {type: 'latestChat'} | {type: 'newChat'} | {type: 'history'} | OpenChat

type Props = {
  documentId: string,
  view: PanelView,
  response: LibraryDocumentChatPanelView_response$key,
  config: AiChatConversation_config$key,
  onOpenChat: (conversationId: string) => void,
}

export default function LibraryDocumentChatPanelView(props: Props) {
  const response = useFragment(
    graphql`
      fragment LibraryDocumentChatPanelView_response on DocumentResponse {
        __typename
        ... on SuccessfulDocumentResponse {
          document {
            id
            latestAiConversations: aiConversations(first: 1) {
              edges {
                node {
                  id
                  ...AiChatConversation_conversation
                }
              }
            }
          }
        }
        ... on DocumentNotFoundResponse {
          userFacingErrorMessage
        }
      }
    `,
    props.response,
  )

  const {view} = props

  switch (response.__typename) {
    case 'SuccessfulDocumentResponse': {
      const latestConversation = response.document.latestAiConversations?.edges[0]?.node ?? null

      switch (view.type) {
        case 'history':
          return <LibraryDocumentChatHistory documentId={props.documentId} onOpenChat={props.onOpenChat} />
        case 'chat':
          return (
            <LibraryDocumentSavedChat
              key={view.conversationId}
              documentId={props.documentId}
              conversationId={view.conversationId}
              config={props.config}
              onNewConversationSaved={props.onOpenChat}
            />
          )
        case 'latestChat':
          return (
            <LibraryDocumentChat
              key={latestConversation?.id ?? 'new'}
              documentId={props.documentId}
              config={props.config}
              conversation={latestConversation}
              onNewConversationSaved={props.onOpenChat}
            />
          )
        case 'newChat':
          return (
            <LibraryDocumentChat
              key="new"
              documentId={props.documentId}
              config={props.config}
              conversation={null}
              onNewConversationSaved={props.onOpenChat}
            />
          )
      }
    }
    case 'DocumentNotFoundResponse':
      return <div sx={styles.message}>{response.userFacingErrorMessage}</div>
    default:
      response.__typename satisfies '%other'
      return null
  }
}
