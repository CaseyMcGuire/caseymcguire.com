import * as React from "react";
import {useSpaNavigate} from "@spa-kit/react-router";
import {useForm, useFormState, UseFormRegister} from "react-hook-form";
import {graphql, useMutation} from "react-relay";
import {AssetPatch, useAssetEditFormMutation} from "__generated__/relay/useAssetEditFormMutation.graphql";
import {RouteTarget} from "__generated__/routes/LibraryRoutes";

const UNEXPECTED_ERROR_MESSAGE = "Something went wrong. Please try again."

type AssetEditFormValues = {
  displayName: string,
}

type AssetEditForm = {
  register: UseFormRegister<AssetEditFormValues>,
  displayNameError: string | null,
  formError: string | null,
  hasChanges: boolean,
  isSaving: boolean,
  save: (event: React.SubmitEvent<HTMLFormElement>) => void,
}

// Holds what is typed into the edit form of one asset and saves it. A save sends a patch for
// each field that was changed, then goes to the page given to return to. A value the server
// refuses is reported against its field; any other failure is reported for the whole form.
//
// The errors and the changed fields are read through useFormState, not from the object useForm
// returns: that object stays the same between renders, so the React Compiler would not see
// them change.
export function useAssetEditForm(assetId: string, savedDisplayName: string, returnTo: RouteTarget): AssetEditForm {
  const navigate = useSpaNavigate()

  const {register, handleSubmit, setError, control} = useForm<AssetEditFormValues>({
    defaultValues: {displayName: savedDisplayName},
  })
  const {errors, dirtyFields, isDirty} = useFormState({control})

  const [commitUpdateAsset, isSaving] = useMutation<useAssetEditFormMutation>(
    graphql`
      mutation useAssetEditFormMutation($input: UpdateAssetInput!) {
        updateAsset(input: $input) {
          __typename
          ... on SuccessfulUpdateAsset {
            asset {
              id
              displayName
            }
          }
          ... on FailedUpdateAsset {
            invalidField
            userFacingErrorMessage
          }
        }
      }
    `
  )

  function buildPatches(values: AssetEditFormValues): AssetPatch[] {
    const patches: AssetPatch[] = []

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

  function saveValues(values: AssetEditFormValues) {
    commitUpdateAsset({
      variables: {input: {assetId, patches: buildPatches(values)}},
      onCompleted: response => {
        switch (response.updateAsset.__typename) {
          case 'SuccessfulUpdateAsset':
            navigate(returnTo)
            break
          case 'FailedUpdateAsset':
            showFailure(response.updateAsset.invalidField, response.updateAsset.userFacingErrorMessage)
            break
          default:
            response.updateAsset.__typename satisfies '%other'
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
