import {useState} from "react";
import {graphql, useMutation} from "react-relay";
import {useDocumentUploadStartMutation} from "__generated__/relay/useDocumentUploadStartMutation.graphql";
import {useDocumentUploadConfirmMutation} from "__generated__/relay/useDocumentUploadConfirmMutation.graphql";

const PDF_CONTENT_TYPE = 'application/pdf'
const MAX_FILE_SIZE_IN_MEGABYTES = 50
const MAX_FILE_SIZE_IN_BYTES = MAX_FILE_SIZE_IN_MEGABYTES * 1024 * 1024
const UNEXPECTED_ERROR_MESSAGE = "Something went wrong. Please try again."

type DocumentUpload = {
  uploadFile: (file: File) => Promise<void>,
  isUploading: boolean,
  errorMessage: string | null,
}

type StartDocumentUploadResponse = useDocumentUploadStartMutation['response']['startDocumentUpload']
type ConfirmDocumentUploadResponse = useDocumentUploadConfirmMutation['response']['confirmDocumentUpload']

export function useDocumentUpload(connectionId: string): DocumentUpload {
  const [isUploading, setIsUploading] = useState<boolean>(false)
  const [errorMessage, setErrorMessage] = useState<string | null>(null)

  const [commitStartDocumentUpload] = useMutation<useDocumentUploadStartMutation>(
    graphql`
      mutation useDocumentUploadStartMutation($input: StartDocumentUploadInput!, $connections: [ID!]!) {
        startDocumentUpload(input: $input) {
          __typename
          ... on SuccessfulStartDocumentUpload {
            uploadUrl
            documentEdge @prependEdge(connections: $connections) {
              cursor
              node {
                id
                ...LibraryDocumentRow_document
              }
            }
          }
          ... on FailedStartDocumentUpload {
            userFacingErrorMessage
          }
        }
      }
    `
  )

  const [commitConfirmDocumentUpload] = useMutation<useDocumentUploadConfirmMutation>(
    graphql`
      mutation useDocumentUploadConfirmMutation($input: ConfirmDocumentUploadInput!) {
        confirmDocumentUpload(input: $input) {
          __typename
          ... on SuccessfulConfirmDocumentUpload {
            document {
              id
              ...LibraryDocumentRow_document
            }
          }
          ... on FailedConfirmDocumentUpload {
            userFacingErrorMessage
            failedDocument {
              id
              ...LibraryDocumentRow_document
            }
          }
        }
      }
    `
  )

  function startDocumentUpload(fileName: string): Promise<StartDocumentUploadResponse> {
    return new Promise((resolve, reject) => {
      commitStartDocumentUpload({
        variables: {input: {fileName}, connections: [connectionId]},
        onCompleted: response => resolve(response.startDocumentUpload),
        onError: reject,
      })
    })
  }

  function confirmDocumentUpload(assetId: string): Promise<ConfirmDocumentUploadResponse> {
    return new Promise((resolve, reject) => {
      commitConfirmDocumentUpload({
        variables: {input: {assetId}},
        onCompleted: response => resolve(response.confirmDocumentUpload),
        onError: reject,
      })
    })
  }

  async function sendFileAndConfirmUpload(file: File, uploadUrl: string, assetId: string) {
    await sendFileToStorage(uploadUrl, file)

    const confirmResponse = await confirmDocumentUpload(assetId)

    switch (confirmResponse.__typename) {
      case 'SuccessfulConfirmDocumentUpload':
        break
      case 'FailedConfirmDocumentUpload':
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
      const startResponse = await startDocumentUpload(file.name)

      switch (startResponse.__typename) {
        case 'SuccessfulStartDocumentUpload':
          await sendFileAndConfirmUpload(file, startResponse.uploadUrl, startResponse.documentEdge.node.id)
          break
        case 'FailedStartDocumentUpload':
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
