import {Control, useFieldArray, useFormState, UseFormGetValues, UseFormRegister, UseFormRegisterReturn} from "react-hook-form";
import {DocumentEditFormValues} from "apps/Library/components/documentEditFormValues";
import {
  canIndent,
  canOutdent,
  changeLevelOfRowAndItsDescendants,
  hasChildren,
  TableOfContentsEntry,
  toRows,
} from "apps/Library/components/tableOfContentsRows";

export type TableOfContentsEditorRow = {
  id: string,
  level: number,
  titleError: string | null,
  pageNumberError: string | null,
  canOutdent: boolean,
  canIndent: boolean,
  canRemove: boolean,
}

export type TableOfContentsEditing = {
  rows: TableOfContentsEditorRow[],
  error: string | null,
  registerTitle: (index: number) => UseFormRegisterReturn,
  registerPageNumber: (index: number) => UseFormRegisterReturn,
  outdentEntry: (index: number) => void,
  indentEntry: (index: number) => void,
  addEntryBelow: (index: number) => void,
  addEntryAtEnd: () => void,
  removeEntry: (index: number) => void,
  replaceEntries: (entries: TableOfContentsEntry[]) => void,
}

/**
 * Edits the table of contents of the document edit form as rows, one per entry, each with a level
 * that says how deeply it is nested. An entry is indented and outdented together with the entries
 * under it, and can be removed only once nothing is under it.
 *
 * What is typed into a row is read with getValues. The fields of useFieldArray are used only to
 * draw the rows: their titles and pages are as they were when a row was last added, removed or
 * replaced.
 */
export function useTableOfContentsEditing(
  control: Control<DocumentEditFormValues>,
  register: UseFormRegister<DocumentEditFormValues>,
  getValues: UseFormGetValues<DocumentEditFormValues>,
): TableOfContentsEditing {
  const {errors} = useFormState({control})
  const {fields, append, insert, remove, replace} = useFieldArray({control, name: 'tableOfContents'})

  function registerTitle(index: number): UseFormRegisterReturn {
    return register(`tableOfContents.${index}.title`, {
      validate: title => title.trim() !== '' || 'An entry needs a title',
    })
  }

  function registerPageNumber(index: number): UseFormRegisterReturn {
    return register(`tableOfContents.${index}.pageNumber`, {
      validate: pageNumber => isBlankOrPageNumber(pageNumber) || 'A page is a whole number, 1 or more',
    })
  }

  function outdentEntry(index: number) {
    replace(changeLevelOfRowAndItsDescendants(getValues('tableOfContents'), index, -1))
  }

  function indentEntry(index: number) {
    replace(changeLevelOfRowAndItsDescendants(getValues('tableOfContents'), index, 1))
  }

  function addEntryBelow(index: number) {
    const rows = getValues('tableOfContents')
    const level = hasChildren(rows, index) ? rows[index].level + 1 : rows[index].level

    insert(index + 1, {title: '', pageNumber: '', level})
  }

  function addEntryAtEnd() {
    append({title: '', pageNumber: '', level: 0})
  }

  function removeEntry(index: number) {
    remove(index)
  }

  function replaceEntries(entries: TableOfContentsEntry[]) {
    replace(toRows(entries))
  }

  const rows = fields.map((field, index) => ({
    id: field.id,
    level: field.level,
    titleError: errors.tableOfContents?.[index]?.title?.message ?? null,
    pageNumberError: errors.tableOfContents?.[index]?.pageNumber?.message ?? null,
    canOutdent: canOutdent(fields, index),
    canIndent: canIndent(fields, index),
    canRemove: !hasChildren(fields, index),
  }))

  return {
    rows,
    error: errors.root?.tableOfContents?.message ?? null,
    registerTitle,
    registerPageNumber,
    outdentEntry,
    indentEntry,
    addEntryBelow,
    addEntryAtEnd,
    removeEntry,
    replaceEntries,
  }
}

function isBlankOrPageNumber(text: string): boolean {
  if (text.trim() === '') {
    return true
  }

  const number = Number(text)

  return Number.isInteger(number) && number >= 1
}
