import * as React from "react";
import * as stylex from "@stylexjs/stylex";
import {graphql, usePaginationFragment} from "react-relay";
import {LibraryDocumentList_query$key} from "__generated__/relay/LibraryDocumentList_query.graphql";
import {LibraryDocumentListPaginationQuery} from "__generated__/relay/LibraryDocumentListPaginationQuery.graphql";
import LibraryDocumentTable from "apps/Library/components/LibraryDocumentTable";
import LibraryUploadButton from "apps/Library/components/LibraryUploadButton";
import {useDocumentUpload} from "apps/Library/components/useDocumentUpload";

const PAGE_SIZE = 20

const styles = stylex.create({
  uploadButton: {
    marginBottom: 24,
  },
  loadMore: {
    marginTop: 16,
    cursor: 'pointer',
  },
});

type Props = {
  query: LibraryDocumentList_query$key,
}

export default function LibraryDocumentList(props: Props) {
  const {data, loadNext, hasNext, isLoadingNext} = usePaginationFragment<
    LibraryDocumentListPaginationQuery,
    LibraryDocumentList_query$key
  >(
    graphql`
      fragment LibraryDocumentList_query on Query
      @argumentDefinitions(
        first: { type: "Int", defaultValue: 20 }
        after: { type: "String" }
      )
      @refetchable(queryName: "LibraryDocumentListPaginationQuery") {
        documents(first: $first, after: $after)
        @connection(key: "LibraryDocumentList_documents") {
          __id
          edges {
            node {
              id
              ...LibraryDocumentRow_document
            }
          }
        }
      }
    `,
    props.query
  )

  const connectionId = data.documents.__id
  const {uploadFile, isUploading, errorMessage} = useDocumentUpload(connectionId)

  return (
    <div>
      <div sx={styles.uploadButton}>
        <LibraryUploadButton
          onFileChosen={uploadFile}
          isUploading={isUploading}
          errorMessage={errorMessage}
        />
      </div>
      <LibraryDocumentTable edges={data.documents.edges} connectionId={connectionId} />
      {hasNext && (
        <button
          sx={styles.loadMore}
          disabled={isLoadingNext}
          onClick={() => loadNext(PAGE_SIZE)}
        >
          {isLoadingNext ? "Loading…" : "Load more"}
        </button>
      )}
    </div>
  )
}
