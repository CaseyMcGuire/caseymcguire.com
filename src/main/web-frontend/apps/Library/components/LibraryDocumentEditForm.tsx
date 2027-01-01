import * as React from "react";
import * as stylex from "@stylexjs/stylex";
import {SpaLink} from "@spa-kit/react-router";
import LibraryTableOfContentsEditor from "apps/Library/components/LibraryTableOfContentsEditor";
import {TableOfContentsEntry} from "apps/Library/components/tableOfContentsRows";
import {useDocumentEditForm} from "apps/Library/components/useDocumentEditForm";
import {RouteTarget} from "__generated__/routes/LibraryRoutes";

const styles = stylex.create({
  form: {
    display: 'flex',
    flexDirection: 'column',
    gap: 16,
  },
  field: {
    display: 'flex',
    flexDirection: 'column',
    gap: 6,
  },
  label: {
    fontSize: 14,
    fontWeight: 'bold',
  },
  input: {
    fontFamily: 'inherit',
    fontSize: 14,
    paddingVertical: 8,
    paddingHorizontal: 10,
    borderWidth: 1,
    borderStyle: 'solid',
    borderColor: '#D4D4D4',
    borderRadius: 6,
  },
  invalidInput: {
    borderColor: '#B91C1C',
  },
  error: {
    fontSize: 14,
    color: '#B91C1C',
  },
  actions: {
    display: 'flex',
    alignItems: 'center',
    gap: 16,
  },
  saveButton: {
    fontFamily: 'inherit',
    fontSize: 14,
    paddingVertical: 8,
    paddingHorizontal: 16,
    color: '#FFFFFF',
    backgroundColor: '#2563EB',
    borderWidth: 0,
    borderRadius: 6,
    cursor: 'pointer',
    ':disabled': {
      cursor: 'default',
      opacity: 0.5,
    },
  },
  cancelLink: {
    fontSize: 14,
    color: '#525252',
    textDecoration: 'none',
  },
});

type Props = {
  assetId: string,
  displayName: string,
  tableOfContents: TableOfContentsEntry[],
  returnTo: RouteTarget,
}

export default function LibraryDocumentEditForm(props: Props) {
  const form = useDocumentEditForm(props.assetId, props.displayName, props.tableOfContents, props.returnTo)
  const canSave = form.hasChanges && !form.isSaving

  return (
    <form sx={styles.form} onSubmit={form.save}>
      <div sx={styles.field}>
        <label sx={styles.label} htmlFor="document-display-name">Name</label>

        <input
          id="document-display-name"
          sx={[styles.input, form.displayNameError != null && styles.invalidInput]}
          {...form.register('displayName')}
        />

        {form.displayNameError != null && <div sx={styles.error}>{form.displayNameError}</div>}
      </div>

      <div sx={styles.field}>
        <div sx={styles.label}>Table of contents</div>

        <LibraryTableOfContentsEditor editing={form.tableOfContents} generation={form.tableOfContentsGeneration} />
      </div>

      {form.formError != null && <div sx={styles.error}>{form.formError}</div>}

      <div sx={styles.actions}>
        <button sx={styles.saveButton} type="submit" disabled={!canSave}>
          Save
        </button>

        <SpaLink to={props.returnTo} {...stylex.props(styles.cancelLink)}>
          Cancel
        </SpaLink>
      </div>
    </form>
  )
}
