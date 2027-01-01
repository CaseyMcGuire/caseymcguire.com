import * as React from "react";
import {graphql, useMutation} from "react-relay";
import {useTableOfContentsGenerationMutation} from "__generated__/relay/useTableOfContentsGenerationMutation.graphql";
import {TableOfContentsEntry} from "apps/Library/components/tableOfContentsRows";

const UNEXPECTED_ERROR_MESSAGE = "Something went wrong. Please try again."

export type TableOfContentsGeneration = {
  generate: () => void,
  isGenerating: boolean,
  error: string | null,
}

/**
 * Asks AI to generate a table of contents for one document and hands the result to the given
 * callback. Nothing is saved. A table of contents that could not be generated is reported as an error.
 */
export function useTableOfContentsGeneration(
  assetId: string,
  onGenerated: (tableOfContents: TableOfContentsEntry[]) => void,
): TableOfContentsGeneration {
  const [error, setError] = React.useState<string | null>(null)

  const [commitGenerate, isGenerating] = useMutation<useTableOfContentsGenerationMutation>(
    graphql`
      mutation useTableOfContentsGenerationMutation($input: GenerateDocumentTableOfContentsInput!) {
        generateDocumentTableOfContents(input: $input) {
          __typename
          ... on SuccessfulGenerateDocumentTableOfContents {
            tableOfContents
          }
          ... on FailedGenerateDocumentTableOfContents {
            userFacingErrorMessage
          }
        }
      }
    `
  )

  function generate() {
    setError(null)

    commitGenerate({
      variables: {input: {assetId}},
      onCompleted: response => {
        const result = response.generateDocumentTableOfContents

        switch (result.__typename) {
          case 'SuccessfulGenerateDocumentTableOfContents':
            onGenerated(result.tableOfContents as TableOfContentsEntry[])
            break
          case 'FailedGenerateDocumentTableOfContents':
            setError(result.userFacingErrorMessage)
            break
          default:
            result.__typename satisfies '%other'
            setError(UNEXPECTED_ERROR_MESSAGE)
        }
      },
      onError: requestError => {
        console.error(requestError)
        setError(UNEXPECTED_ERROR_MESSAGE)
      },
    })
  }

  return {generate, isGenerating, error}
}
