import * as React from "react";
import * as stylex from "@stylexjs/stylex";
import {SpaLink} from "@spa-kit/react-router";
import {graphql} from "react-relay";
import {useLazyLoadQuery} from "react-relay/hooks";
import LibraryAssetEditForm from "apps/Library/components/LibraryAssetEditForm";
import {LibraryAssetEditPageQuery} from "__generated__/relay/LibraryAssetEditPageQuery.graphql";
import {LibraryRoutes, RouteTarget} from "__generated__/routes/LibraryRoutes";

const styles = stylex.create({
  page: {
    maxWidth: 640,
    marginHorizontal: 'auto',
    padding: 24,
    fontFamily: 'Inter, sans-serif',
  },
  backLink: {
    fontSize: 14,
    color: '#2563EB',
    textDecoration: 'none',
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

export default function LibraryAssetEditPage(props: Props) {
  const data = useLazyLoadQuery<LibraryAssetEditPageQuery>(
    graphql`
      query LibraryAssetEditPageQuery($id: ID!) {
        asset(id: $id) {
          __typename
          ... on SuccessfulAssetResponse {
            asset {
              id
              displayName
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
  const returnTo = props.wasOpenedFromViewer
    ? LibraryRoutes.ViewAsset({assetId: props.assetId})
    : LibraryRoutes.LibraryIndex()

  switch (response.__typename) {
    case 'SuccessfulAssetResponse':
      return (
        <div sx={styles.page}>
          <LibraryBackLink to={returnTo} />

          <h1 sx={styles.title}>Edit details</h1>

          <LibraryAssetEditForm
            assetId={response.asset.id}
            displayName={response.asset.displayName}
            returnTo={returnTo}
          />
        </div>
      )
    case 'AssetNotFoundResponse':
      return (
        <div sx={styles.page}>
          <LibraryBackLink to={LibraryRoutes.LibraryIndex()} />

          <div sx={styles.message}>{response.userFacingErrorMessage}</div>
        </div>
      )
    default:
      response.__typename satisfies '%other'
      return null
  }
}

type LibraryBackLinkProps = {
  to: RouteTarget,
}

function LibraryBackLink(props: LibraryBackLinkProps) {
  return (
    <SpaLink to={props.to} {...stylex.props(styles.backLink)}>
      ← Back
    </SpaLink>
  )
}
