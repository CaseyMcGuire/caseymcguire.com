export type TableOfContentsEntry = {
  title: string,
  pageNumber: number | null,
  children: TableOfContentsEntry[],
}

/** One line of the table of contents editor: an entry without its children, and how deeply it is nested. */
export type TableOfContentsRow = {
  title: string,
  pageNumber: string,
  level: number,
}

type RowWithLevel = {
  level: number,
}

export function toRows(entries: TableOfContentsEntry[], level: number = 0): TableOfContentsRow[] {
  return entries.flatMap(entry => [
    {
      title: entry.title,
      pageNumber: entry.pageNumber == null ? '' : String(entry.pageNumber),
      level,
    },
    ...toRows(entry.children, level + 1),
  ])
}

export function toEntries(rows: TableOfContentsRow[]): TableOfContentsEntry[] {
  const topLevelEntries: TableOfContentsEntry[] = []
  const childrenOfEachOpenLevel: TableOfContentsEntry[][] = [topLevelEntries]

  for (const row of rows) {
    const entry: TableOfContentsEntry = {
      title: row.title,
      pageNumber: row.pageNumber === '' ? null : Number(row.pageNumber),
      children: [],
    }

    childrenOfEachOpenLevel.length = row.level + 1
    childrenOfEachOpenLevel[row.level].push(entry)
    childrenOfEachOpenLevel.push(entry.children)
  }

  return topLevelEntries
}

export function areSameEntries(first: TableOfContentsEntry[], second: TableOfContentsEntry[]): boolean {
  if (first.length !== second.length) {
    return false
  }

  return first.every((entry, index) => {
    const other = second[index]

    return entry.title === other.title
      && entry.pageNumber === other.pageNumber
      && areSameEntries(entry.children, other.children)
  })
}

export function hasChildren(rows: RowWithLevel[], index: number): boolean {
  return countDescendants(rows, index) > 0
}

export function canIndent(rows: RowWithLevel[], index: number): boolean {
  return index > 0 && rows[index].level <= rows[index - 1].level
}

export function canOutdent(rows: RowWithLevel[], index: number): boolean {
  return rows[index].level > 0
}

export function changeLevelOfRowAndItsDescendants<Row extends RowWithLevel>(
  rows: Row[],
  index: number,
  change: number,
): Row[] {
  const lastIndexToChange = index + countDescendants(rows, index)

  return rows.map((row, rowIndex) => {
    const isRowOrDescendant = rowIndex >= index && rowIndex <= lastIndexToChange

    return isRowOrDescendant ? {...row, level: row.level + change} : row
  })
}

function countDescendants(rows: RowWithLevel[], index: number): number {
  const firstRowAfterDescendants = rows.findIndex((row, rowIndex) => rowIndex > index && row.level <= rows[index].level)

  return firstRowAfterDescendants === -1
    ? rows.length - index - 1
    : firstRowAfterDescendants - index - 1
}
