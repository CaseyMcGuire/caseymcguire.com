import {AssetFailureReason} from "__generated__/relay/LibraryDocumentRow_document.graphql";

export function getFailureReasonLabel(reason: AssetFailureReason): string {
  switch (reason) {
    case 'FILE_MISSING':
      return "the file did not reach storage"
    case 'NOT_A_PDF':
      return "it is not a PDF"
    case 'TOO_LARGE':
      return "it is over the size limit"
    case 'TIMED_OUT':
      return "the upload was not finished in time"
    default:
      reason satisfies '%future added value'
      return "the reason is unknown"
  }
}
