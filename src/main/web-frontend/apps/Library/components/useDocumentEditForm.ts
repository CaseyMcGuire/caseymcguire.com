import * as React from "react";
import {useSpaNavigate} from "@spa-kit/react-router";
import {useForm, useFormState, UseFormRegister} from "react-hook-form";
import {graphql, useMutation} from "react-relay";
import {DocumentPatch, useDocumentEditFormMutation} from "__generated__/relay/useDocumentEditFormMutation.graphql";
import {RouteTarget} from "__generated__/routes/LibraryRoutes";

const UNEXPECTED_ERROR_MESSAGE = "Something went wrong. Please try again."

type DocumentEditFormValues = {
  displayName: string,
}

type DocumentEditForm = {
  register: UseFormRegister<DocumentEditFormValues>,
  displayNameError: string | null,
  formError: string | null,
  hasChanges: boolean,
  isSaving: boolean,
  save: (event: React.SubmitEvent<HTMLFormElement>) => void,
}

// Holds what is typed into the edit form of one document and saves it. A save sends a patch for
// each field that was changed, then goes to the page given to return to. A value the server
// refuses is reported against its field; any other failure is reported for the whole form.
//
// The errors and the changed fields are read through useFormState, not from the object useForm
// returns: that object stays the same between renders, so the React Compiler would not see
// them change.
export function useDocumentEditForm(assetId: string, savedDisplayName: string, returnTo: RouteTarget): DocumentEditForm {
  const navigate = useSpaNavigate()

  const {register, handleSubmit, setError, control} = useForm<DocumentEditFormValues>({
    defaultValues: {displayName: savedDisplayName},
  })
  const {errors, dirtyFields, isDirty} = useFormState({control})

  const [commitUpdateDocument, isSaving] = useMutation<useDocumentEditFormMutation>(
    graphql`
      mutation useDocumentEditFormMutation($input: UpdateDocumentInput!) {
        updateDocument(input: $input) {
          __typename
          ... on SuccessfulUpdateDocument {
            document {
              id
              displayName
            }
          }
          ... on FailedUpdateDocument {
            invalidField
            userFacingErrorMessage
          }
        }
      }
    `
  )

  function buildPatches(values: DocumentEditFormValues): DocumentPatch[] {
    const patches: DocumentPatch[] = []

    if (dirtyFields.displayName) {
      patches.push({setDisplayName: values.displayName})
    }

    return patches
  }

  function showFailure(invalidField: string | null | undefined, message: string) {
    if (invalidField === 'displayName') {
      setError('displayName', {message})
    } else {
      setError('root', {message})
    }
  }

  function saveValues(values: DocumentEditFormValues) {
    commitUpdateDocument({
      variables: {input: {assetId, patches: buildPatches(values)}},
      onCompleted: response => {
        switch (response.updateDocument.__typename) {
          case 'SuccessfulUpdateDocument':
            navigate(returnTo)
            break
          case 'FailedUpdateDocument':
            showFailure(response.updateDocument.invalidField, response.updateDocument.userFacingErrorMessage)
            break
          default:
            response.updateDocument.__typename satisfies '%other'
            setError('root', {message: UNEXPECTED_ERROR_MESSAGE})
        }
      },
      onError: error => {
        console.error(error)
        setError('root', {message: UNEXPECTED_ERROR_MESSAGE})
      },
    })
  }

  return {
    register,
    displayNameError: errors.displayName?.message ?? null,
    formError: errors.root?.message ?? null,
    hasChanges: isDirty,
    isSaving,
    save: handleSubmit(saveValues),
  }
}
