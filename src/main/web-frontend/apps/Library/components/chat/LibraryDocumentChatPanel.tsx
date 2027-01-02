import * as React from "react";
import {Suspense, useState} from "react";
import * as stylex from "@stylexjs/stylex";
import {History, SquarePen} from "lucide-react";
import {graphql} from "react-relay";
import {useLazyLoadQuery} from "react-relay/hooks";
import IconButton from "components/buttons/IconButton";
import LibraryDocumentChatPanelView, {type PanelView} from "apps/Library/components/chat/LibraryDocumentChatPanelView";
import {LibraryDocumentChatPanelQuery} from "__generated__/relay/LibraryDocumentChatPanelQuery.graphql";

const styles = stylex.create({
  panel: {
    display: 'flex',
    flexDirection: 'column',
    height: '100%',
    minHeight: 0,
    backgroundColor: '#fff',
  },
  header: {
    display: 'flex',
    alignItems: 'center',
    gap: 4,
    flexShrink: 0,
    paddingHorizontal: 12,
    paddingVertical: 8,
    borderBottomWidth: 1,
    borderBottomStyle: 'solid',
    borderBottomColor: '#E5E5E5',
  },
  title: {
    marginRight: 'auto',
    fontSize: 14,
    fontWeight: 'bold',
  },
  message: {
    padding: 12,
    fontSize: 14,
    color: '#525252',
  },
});

type Props = {
  documentId: string,
}

export default function LibraryDocumentChatPanel(props: Props) {
  const data = useLazyLoadQuery<LibraryDocumentChatPanelQuery>(
    graphql`
      query LibraryDocumentChatPanelQuery($documentId: ID!) {
        aiChatConfig {
          ...AiChatConversation_config
        }
        document(id: $documentId) {
          ...LibraryDocumentChatPanelView_response
        }
      }
    `,
    {documentId: props.documentId},
    {fetchPolicy: 'network-only'},
  )

  const [view, setView] = useState<PanelView>({type: 'latestChat'})

  const openChat = (conversationId: string) => setView({type: 'chat', conversationId})

  return (
    <div sx={styles.panel}>
      <div sx={styles.header}>
        <span sx={styles.title}>Chat</span>
        <IconButton icon={History} label="Earlier chats" onClick={() => setView({type: 'history'})} />
        <IconButton icon={SquarePen} label="New chat" onClick={() => setView({type: 'newChat'})} />
      </div>

      <Suspense fallback={<div sx={styles.message}>Loading…</div>}>
        <LibraryDocumentChatPanelView
          documentId={props.documentId}
          view={view}
          response={data.document}
          config={data.aiChatConfig}
          onOpenChat={openChat}
        />
      </Suspense>
    </div>
  )
}
