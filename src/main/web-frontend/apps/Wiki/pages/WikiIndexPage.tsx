import WikiPageWrapper from "apps/Wiki/components/WikiPageWrapper";
import {Navigate} from "react-router";
import {graphql} from "react-relay";
import {useLazyLoadQuery} from "react-relay/hooks";
import {WikiIndexPageQuery} from "__generated__/relay/WikiIndexPageQuery.graphql";
import WikiPageLayout from "apps/Wiki/components/WikiPageLayout";
import * as stylex from "@stylexjs/stylex";
import WikiTableOfContents from "apps/Wiki/components/WikiTableOfContents";
import {WikiRoutes} from "__generated__/routes/WikiRoutes";
import type {WikiIndexContext} from "__generated__/routes/WikiRoutes";

type Props = WikiIndexContext;

const styles = stylex.create({
  container: {
    display: 'flex',
    flexDirection: 'column',
    alignItems: 'stretch',
    padding: 16,
    width: '100%',
  },
  title: {
    fontSize: 34,
    fontWeight: 700,
    lineHeight: 1.2,
    marginBottom: 16,
    textAlign: 'center',
  },
})

export default function WikiIndexPage(props: Props) {
  const {wikiId} = props.params;
  const query = graphql`
    query WikiIndexPageQuery(
      $wikiId: ID!
    ) {
      wiki: wikiById(id: $wikiId) {
        id
        name
        ...WikiSidebarFragment_wiki
      }
    }
  `
  const data = useLazyLoadQuery<WikiIndexPageQuery>(
    query,
    {
      wikiId
    }
  )

  const wikiName = data.wiki?.name;
  if (!wikiName) {
    return (
      <Navigate to={WikiRoutes.WikiHome().href} replace />
    )
  }

  return (
    <WikiPageLayout wikiName={wikiName} wikiId={data.wiki!.id} wiki={data.wiki}>
      <div sx={styles.container}>
        <div sx={styles.title}>{wikiName}</div>
        <WikiTableOfContents wiki={data.wiki} />
      </div>
    </WikiPageLayout>
  );
}
