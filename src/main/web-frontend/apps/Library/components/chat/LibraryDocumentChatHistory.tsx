import * as React from "react";
import {graphql} from "react-relay";
import {useLazyLoadQuery} from "react-relay/hooks";
import LibraryDocumentChatHistoryList from "apps/Library/components/chat/LibraryDocumentChatHistoryList";
import {LibraryDocumentChatHistoryQuery} from "__generated__/relay/LibraryDocumentChatHistoryQuery.graphql";

type Props = {
  documentId: string,
  onOpenChat: (conversationId: string) => void,
}

export default function LibraryDocumentChatHistory(props: Props) {
  const data = useLazyLoadQuery<LibraryDocumentChatHistoryQuery>(
    graphql`
      query LibraryDocumentChatHistoryQuery($documentId: ID!) {
        ...LibraryDocumentChatHistoryList_query @arguments(documentId: $documentId)
      }
    `,
    {documentId: props.documentId},
    {fetchPolicy: 'network-only'},
  )

  return <LibraryDocumentChatHistoryList query={data} onOpenChat={props.onOpenChat} />
}
