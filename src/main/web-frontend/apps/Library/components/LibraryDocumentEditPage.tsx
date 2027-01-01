import * as React from "react";
import * as stylex from "@stylexjs/stylex";
import {graphql} from "react-relay";
import {useLazyLoadQuery} from "react-relay/hooks";
import LibraryDocumentEditForm from "apps/Library/components/LibraryDocumentEditForm";
import LibraryBackLink from "apps/Library/components/LibraryBackLink";
import {TableOfContentsEntry} from "apps/Library/components/tableOfContentsRows";
import {LibraryDocumentEditPageQuery} from "__generated__/relay/LibraryDocumentEditPageQuery.graphql";
import {LibraryRoutes} from "__generated__/routes/LibraryRoutes";

const styles = stylex.create({
  page: {
    maxWidth: 640,
    marginHorizontal: 'auto',
    padding: 24,
    fontFamily: 'Inter, sans-serif',
  },
  title: {
    marginTop: 16,
    marginBottom: 24,
    fontSize: 20,
    fontWeight: 'bold',
  },
  message: {
    marginTop: 16,
    fontSize: 14,
    color: '#525252',
  },
});

type Props = {
  assetId: string,
  wasOpenedFromViewer: boolean,
}

export default function LibraryDocumentEditPage(props: Props) {
  const data = useLazyLoadQuery<LibraryDocumentEditPageQuery>(
    graphql`
      query LibraryDocumentEditPageQuery($id: ID!) {
        document(id: $id) {
          __typename
          ... on SuccessfulDocumentResponse {
            document {
              id
              displayName
              tableOfContents
            }
          }
          ... on DocumentNotFoundResponse {
            userFacingErrorMessage
          }
        }
      }
    `,
    {id: props.assetId},
    {fetchPolicy: 'network-only'},
  )

  const response = data.document
  const returnTo = props.wasOpenedFromViewer
    ? LibraryRoutes.ViewAsset({assetId: props.assetId})
    : LibraryRoutes.LibraryIndex()

  switch (response.__typename) {
    case 'SuccessfulDocumentResponse':
      return (
        <div sx={styles.page}>
          <LibraryBackLink to={returnTo} label="Back" />

          <h1 sx={styles.title}>Edit details</h1>

          <LibraryDocumentEditForm
            assetId={response.document.id}
            displayName={response.document.displayName}
            tableOfContents={response.document.tableOfContents as TableOfContentsEntry[]}
            returnTo={returnTo}
          />
        </div>
      )
    case 'DocumentNotFoundResponse':
      return (
        <div sx={styles.page}>
          <LibraryBackLink to={LibraryRoutes.LibraryIndex()} label="Back" />

          <div sx={styles.message}>{response.userFacingErrorMessage}</div>
        </div>
      )
    default:
      response.__typename satisfies '%other'
      return null
  }
}
