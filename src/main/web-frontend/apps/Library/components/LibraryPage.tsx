import * as React from "react";
import * as stylex from "@stylexjs/stylex";
import {graphql} from "react-relay";
import {useLazyLoadQuery} from "react-relay/hooks";
import {LibraryPageQuery} from "__generated__/relay/LibraryPageQuery.graphql";
import LibraryDocumentList from "apps/Library/components/LibraryDocumentList";

const styles = stylex.create({
  container: {
    maxWidth: 960,
    marginHorizontal: 'auto',
    paddingHorizontal: 24,
    paddingVertical: 32,
    fontFamily: 'Inter, sans-serif',
  },
  title: {
    fontSize: 28,
    fontWeight: 'bold',
    marginTop: 0,
    marginBottom: 24,
  },
});

const query = graphql`
  query LibraryPageQuery {
    ...LibraryDocumentList_query
  }
`

export default function LibraryPage() {
  const data = useLazyLoadQuery<LibraryPageQuery>(query, {})

  return (
    <div sx={styles.container}>
      <h1 sx={styles.title}>Library</h1>
      <LibraryDocumentList query={data} />
    </div>
  )
}
