import * as React from "react";
import {useRef} from "react";
import * as stylex from "@stylexjs/stylex";
import Button from "components/buttons/Button";

const styles = stylex.create({
  container: {
    display: 'flex',
    alignItems: 'center',
    gap: 16,
  },
  fileInput: {
    display: 'none',
  },
  error: {
    color: '#B91C1C',
    fontSize: 14,
  },
});

type Props = {
  onFileChosen: (file: File) => void,
  isUploading: boolean,
  errorMessage: string | null,
}

export default function LibraryUploadButton(props: Props) {
  const fileInputRef = useRef<HTMLInputElement>(null)

  return (
    <div sx={styles.container}>
      <input
        ref={fileInputRef}
        sx={styles.fileInput}
        type="file"
        accept="application/pdf"
        onChange={event => {
          const file = event.target.files?.[0]
          // Cleared so that choosing the same file again fires onChange.
          event.target.value = ""

          if (file != null) {
            props.onFileChosen(file)
          }
        }}
      />
      <Button
        text={props.isUploading ? "Uploading…" : "Upload a PDF"}
        state={props.isUploading ? 'loading' : 'active'}
        onClick={() => fileInputRef.current?.click()}
      />
      {props.errorMessage != null && <span sx={styles.error}>{props.errorMessage}</span>}
    </div>
  )
}
