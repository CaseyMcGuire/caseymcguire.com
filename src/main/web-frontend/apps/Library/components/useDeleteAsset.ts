import {graphql, useMutation} from "react-relay";
import {useDeleteAssetMutation} from "__generated__/relay/useDeleteAssetMutation.graphql";

const UNEXPECTED_ERROR_MESSAGE = "Something went wrong. Please try again."

type AssetDeletion = {
  deleteAsset: (assetId: string) => void,
  isDeleting: boolean,
}

export function useDeleteAsset(connectionId: string): AssetDeletion {
  const [commitDeleteAsset, isDeleting] = useMutation<useDeleteAssetMutation>(
    graphql`
      mutation useDeleteAssetMutation($input: DeleteAssetInput!, $connections: [ID!]!) {
        deleteAsset(input: $input) {
          __typename
          ... on SuccessfulDeleteAsset {
            deletedAssetId @deleteEdge(connections: $connections)
          }
          ... on FailedDeleteAsset {
            userFacingErrorMessage
          }
        }
      }
    `
  )

  function deleteAsset(assetId: string) {
    commitDeleteAsset({
      variables: {input: {assetId}, connections: [connectionId]},
      onCompleted: response => {
        switch (response.deleteAsset.__typename) {
          case 'SuccessfulDeleteAsset':
            break
          case 'FailedDeleteAsset':
            window.alert(response.deleteAsset.userFacingErrorMessage)
            break
          default:
            response.deleteAsset.__typename satisfies '%other'
            window.alert(UNEXPECTED_ERROR_MESSAGE)
        }
      },
      onError: error => {
        console.error(error)
        window.alert(UNEXPECTED_ERROR_MESSAGE)
      },
    })
  }

  return {deleteAsset, isDeleting}
}
