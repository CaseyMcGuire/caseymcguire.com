import {useState} from "react";
import {graphql, useMutation} from "react-relay";
import {useAssetUploadStartMutation} from "__generated__/relay/useAssetUploadStartMutation.graphql";
import {useAssetUploadConfirmMutation} from "__generated__/relay/useAssetUploadConfirmMutation.graphql";

const PDF_CONTENT_TYPE = 'application/pdf'
const MAX_FILE_SIZE_IN_MEGABYTES = 50
const MAX_FILE_SIZE_IN_BYTES = MAX_FILE_SIZE_IN_MEGABYTES * 1024 * 1024
const UNEXPECTED_ERROR_MESSAGE = "Something went wrong. Please try again."

type AssetUpload = {
  uploadFile: (file: File) => Promise<void>,
  isUploading: boolean,
  errorMessage: string | null,
}

type StartAssetUploadResponse = useAssetUploadStartMutation['response']['startAssetUpload']
type ConfirmAssetUploadResponse = useAssetUploadConfirmMutation['response']['confirmAssetUpload']

export function useAssetUpload(connectionId: string): AssetUpload {
  const [isUploading, setIsUploading] = useState<boolean>(false)
  const [errorMessage, setErrorMessage] = useState<string | null>(null)

  const [commitStartAssetUpload] = useMutation<useAssetUploadStartMutation>(
    graphql`
      mutation useAssetUploadStartMutation($input: StartAssetUploadInput!, $connections: [ID!]!) {
        startAssetUpload(input: $input) {
          __typename
          ... on SuccessfulStartAssetUpload {
            uploadUrl
            assetEdge @prependEdge(connections: $connections) {
              cursor
              node {
                id
                ...LibraryAssetRow_asset
              }
            }
          }
          ... on FailedStartAssetUpload {
            userFacingErrorMessage
          }
        }
      }
    `
  )

  const [commitConfirmAssetUpload] = useMutation<useAssetUploadConfirmMutation>(
    graphql`
      mutation useAssetUploadConfirmMutation($input: ConfirmAssetUploadInput!) {
        confirmAssetUpload(input: $input) {
          __typename
          ... on SuccessfulConfirmAssetUpload {
            asset {
              id
              ...LibraryAssetRow_asset
            }
          }
          ... on FailedConfirmAssetUpload {
            userFacingErrorMessage
            failedAsset {
              id
              ...LibraryAssetRow_asset
            }
          }
        }
      }
    `
  )

  function startAssetUpload(fileName: string): Promise<StartAssetUploadResponse> {
    return new Promise((resolve, reject) => {
      commitStartAssetUpload({
        variables: {input: {fileName}, connections: [connectionId]},
        onCompleted: response => resolve(response.startAssetUpload),
        onError: reject,
      })
    })
  }

  function confirmAssetUpload(assetId: string): Promise<ConfirmAssetUploadResponse> {
    return new Promise((resolve, reject) => {
      commitConfirmAssetUpload({
        variables: {input: {assetId}},
        onCompleted: response => resolve(response.confirmAssetUpload),
        onError: reject,
      })
    })
  }

  async function sendFileAndConfirmUpload(file: File, uploadUrl: string, assetId: string) {
    await sendFileToStorage(uploadUrl, file)

    const confirmResponse = await confirmAssetUpload(assetId)

    switch (confirmResponse.__typename) {
      case 'SuccessfulConfirmAssetUpload':
        break
      case 'FailedConfirmAssetUpload':
        setErrorMessage(confirmResponse.userFacingErrorMessage)
        break
      default:
        confirmResponse.__typename satisfies '%other'
        setErrorMessage(UNEXPECTED_ERROR_MESSAGE)
    }
  }

  async function uploadFile(file: File) {
    const problemWithFile = findProblemWithFile(file)

    if (problemWithFile != null) {
      setErrorMessage(problemWithFile)
      return
    }

    setErrorMessage(null)
    setIsUploading(true)

    try {
      const startResponse = await startAssetUpload(file.name)

      switch (startResponse.__typename) {
        case 'SuccessfulStartAssetUpload':
          await sendFileAndConfirmUpload(file, startResponse.uploadUrl, startResponse.assetEdge.node.id)
          break
        case 'FailedStartAssetUpload':
          setErrorMessage(startResponse.userFacingErrorMessage)
          break
        default:
          startResponse.__typename satisfies '%other'
          setErrorMessage(UNEXPECTED_ERROR_MESSAGE)
      }
    } catch (error) {
      console.error(error)
      setErrorMessage(UNEXPECTED_ERROR_MESSAGE)
    } finally {
      setIsUploading(false)
    }
  }

  return {uploadFile, isUploading, errorMessage}
}

function findProblemWithFile(file: File): string | null {
  if (file.type !== PDF_CONTENT_TYPE) {
    return "Only PDF files can be uploaded."
  }

  if (file.size > MAX_FILE_SIZE_IN_BYTES) {
    return `Files can be at most ${MAX_FILE_SIZE_IN_MEGABYTES} MB.`
  }

  return null
}

async function sendFileToStorage(uploadUrl: string, file: File) {
  try {
    const response = await fetch(uploadUrl, {
      method: 'PUT',
      headers: {'Content-Type': file.type},
      body: file,
    })

    if (!response.ok) {
      console.error(`Storage rejected the upload with status ${response.status}`, await response.text())
    }
  } catch (error) {
    console.error(error)
  }
}
