import {graphql, useMutation} from "react-relay";
import {useDeleteDocumentMutation} from "__generated__/relay/useDeleteDocumentMutation.graphql";

const UNEXPECTED_ERROR_MESSAGE = "Something went wrong. Please try again."

type DocumentDeletion = {
  deleteDocument: (assetId: string) => void,
  isDeleting: boolean,
}

export function useDeleteDocument(connectionId: string): DocumentDeletion {
  const [commitDeleteDocument, isDeleting] = useMutation<useDeleteDocumentMutation>(
    graphql`
      mutation useDeleteDocumentMutation($input: DeleteDocumentInput!, $connections: [ID!]!) {
        deleteDocument(input: $input) {
          __typename
          ... on SuccessfulDeleteDocument {
            deletedAssetId @deleteEdge(connections: $connections)
          }
          ... on FailedDeleteDocument {
            userFacingErrorMessage
          }
        }
      }
    `
  )

  function deleteDocument(assetId: string) {
    commitDeleteDocument({
      variables: {input: {assetId}, connections: [connectionId]},
      onCompleted: response => {
        switch (response.deleteDocument.__typename) {
          case 'SuccessfulDeleteDocument':
            break
          case 'FailedDeleteDocument':
            window.alert(response.deleteDocument.userFacingErrorMessage)
            break
          default:
            response.deleteDocument.__typename satisfies '%other'
            window.alert(UNEXPECTED_ERROR_MESSAGE)
        }
      },
      onError: error => {
        console.error(error)
        window.alert(UNEXPECTED_ERROR_MESSAGE)
      },
    })
  }

  return {deleteDocument, isDeleting}
}
