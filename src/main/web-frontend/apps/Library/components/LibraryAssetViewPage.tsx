import * as React from "react";
import * as stylex from "@stylexjs/stylex";
import {SpaLink} from "@spa-kit/react-router";
import {graphql} from "react-relay";
import {useLazyLoadQuery} from "react-relay/hooks";
import PdfViewer from "apps/Library/components/pdf/PdfViewer";
import {LibraryAssetViewPageQuery} from "__generated__/relay/LibraryAssetViewPageQuery.graphql";
import {LibraryRoutes} from "__generated__/routes/LibraryRoutes";

const styles = stylex.create({
  page: {
    display: 'flex',
    flexDirection: 'column',
    height: '100vh',
    fontFamily: 'Inter, sans-serif',
  },
  header: {
    display: 'flex',
    alignItems: 'baseline',
    gap: 16,
    paddingHorizontal: 24,
    paddingVertical: 12,
    borderBottomWidth: 1,
    borderBottomStyle: 'solid',
    borderBottomColor: '#E5E5E5',
  },
  backLink: {
    flexShrink: 0,
    fontSize: 14,
    color: '#2563EB',
    textDecoration: 'none',
  },
  name: {
    margin: 0,
    fontSize: 16,
    fontWeight: 'bold',
    overflow: 'hidden',
    textOverflow: 'ellipsis',
    whiteSpace: 'nowrap',
  },
  editLink: {
    flexShrink: 0,
    marginLeft: 'auto',
    fontSize: 14,
    color: '#2563EB',
    textDecoration: 'none',
  },
  message: {
    padding: 24,
    fontSize: 14,
    color: '#525252',
  },
});

type Props = {
  assetId: string,
}

export default function LibraryAssetViewPage(props: Props) {
  const data = useLazyLoadQuery<LibraryAssetViewPageQuery>(
    graphql`
      query LibraryAssetViewPageQuery($id: ID!) {
        asset(id: $id) {
          __typename
          ... on SuccessfulAssetResponse {
            asset {
              displayName
              viewUrl
            }
          }
          ... on AssetNotFoundResponse {
            userFacingErrorMessage
          }
        }
      }
    `,
    {id: props.assetId},
    {fetchPolicy: 'network-only'},
  )

  const response = data.asset

  switch (response.__typename) {
    case 'SuccessfulAssetResponse':
      return (
        <div sx={styles.page}>
          <div sx={styles.header}>
            <LibraryBackLink />
            <h1 sx={styles.name}>{response.asset.displayName}</h1>

            <SpaLink to={LibraryRoutes.EditAsset({assetId: props.assetId}, {from: 'viewer'})} {...stylex.props(styles.editLink)}>
              Edit
            </SpaLink>
          </div>

          {response.asset.viewUrl != null
            ? <PdfViewer url={response.asset.viewUrl} />
            : <div sx={styles.message}>This file has not finished uploading, so there is nothing to show.</div>}
        </div>
      )
    case 'AssetNotFoundResponse':
      return (
        <div sx={styles.page}>
          <div sx={styles.header}>
            <LibraryBackLink />
          </div>

          <div sx={styles.message}>{response.userFacingErrorMessage}</div>
        </div>
      )
    default:
      response.__typename satisfies '%other'
      return null
  }
}

function LibraryBackLink() {
  return (
    <SpaLink to={LibraryRoutes.LibraryIndex()} {...stylex.props(styles.backLink)}>
      ← Library
    </SpaLink>
  )
}
