import * as React from "react";
import * as stylex from "@stylexjs/stylex";
import {graphql, usePaginationFragment} from "react-relay";
import {LibraryDocumentChatHistoryList_query$key} from "__generated__/relay/LibraryDocumentChatHistoryList_query.graphql";
import {LibraryDocumentChatHistoryListPaginationQuery} from "__generated__/relay/LibraryDocumentChatHistoryListPaginationQuery.graphql";

const CHATS_PER_PAGE = 20

const styles = stylex.create({
  list: {
    flexGrow: 1,
    minHeight: 0,
    overflowY: 'auto',
    padding: 8,
  },
  row: {
    display: 'block',
    width: '100%',
    padding: 8,
    borderWidth: 0,
    borderRadius: 4,
    backgroundColor: {
      default: 'transparent',
      ':hover': '#F0F0F0',
    },
    fontFamily: 'inherit',
    fontSize: 14,
    textAlign: 'left',
    overflow: 'hidden',
    textOverflow: 'ellipsis',
    whiteSpace: 'nowrap',
    cursor: 'pointer',
  },
  showMore: {
    color: '#2563EB',
  },
  message: {
    padding: 8,
    fontSize: 14,
    color: '#525252',
  },
});

type Props = {
  query: LibraryDocumentChatHistoryList_query$key,
  onOpenChat: (conversationId: string) => void,
}

export default function LibraryDocumentChatHistoryList(props: Props) {
  const {data, loadNext, hasNext, isLoadingNext} = usePaginationFragment<
    LibraryDocumentChatHistoryListPaginationQuery,
    LibraryDocumentChatHistoryList_query$key
  >(
    graphql`
      fragment LibraryDocumentChatHistoryList_query on Query
      @argumentDefinitions(
        documentId: { type: "ID!" }
        first: { type: "Int", defaultValue: 20 }
        after: { type: "String" }
      )
      @refetchable(queryName: "LibraryDocumentChatHistoryListPaginationQuery") {
        document(id: $documentId) {
          __typename
          ... on SuccessfulDocumentResponse {
            document {
              id
              aiConversations(first: $first, after: $after)
              @connection(key: "LibraryDocumentChatHistoryList_aiConversations") {
                edges {
                  node {
                    id
                    title
                  }
                }
              }
            }
          }
          ... on DocumentNotFoundResponse {
            userFacingErrorMessage
          }
        }
      }
    `,
    props.query,
  )

  const response = data.document

  switch (response.__typename) {
    case 'SuccessfulDocumentResponse': {
      const edges = response.document.aiConversations?.edges ?? []

      if (edges.length === 0) {
        return <div sx={styles.message}>No chats about this document yet.</div>
      }

      return (
        <div sx={styles.list}>
          {edges.map(edge => (
            <button
              key={edge.node.id}
              type="button"
              sx={styles.row}
              onClick={() => props.onOpenChat(edge.node.id)}
            >
              {edge.node.title}
            </button>
          ))}

          {hasNext && (
            <button
              type="button"
              sx={[styles.row, styles.showMore]}
              disabled={isLoadingNext}
              onClick={() => loadNext(CHATS_PER_PAGE)}
            >
              {isLoadingNext ? "Loading…" : "Show more"}
            </button>
          )}
        </div>
      )
    }
    case 'DocumentNotFoundResponse':
      return <div sx={styles.message}>{response.userFacingErrorMessage}</div>
    default:
      response.__typename satisfies '%other'
      return null
  }
}
