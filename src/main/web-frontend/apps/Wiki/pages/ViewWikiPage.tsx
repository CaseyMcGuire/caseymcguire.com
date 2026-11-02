import {graphql} from "react-relay";
import {useLazyLoadQuery} from "react-relay/hooks";
import {ViewWikiPageQuery} from "__generated__/relay/ViewWikiPageQuery.graphql";
import WikiPageContent from "apps/Wiki/components/WikiPageContent";
import {Navigate} from "react-router";
import WikiPageLayout from "apps/Wiki/components/WikiPageLayout";
import {useEffect} from "react";
import {WikiRoutes} from "__generated__/routes/WikiRoutes";
import type {WikiPageContext} from "__generated__/routes/WikiRoutes";

type Props = WikiPageContext;

export default function ViewWikiPage(props: Props) {
  const {pageId, wikiId} = props.params;
  const query = graphql`
    query ViewWikiPageQuery(
      $wikiId: ID!,
      $wikiPageId: ID!
    ) {
      wiki: wikiById(id: $wikiId) {
        id
        name
        ...WikiSidebarFragment_wiki
      }
      wikiPageById(id: $wikiPageId) {
        ...WikiPageContent_page
      }
    }
  `

  useEffect(() => {
    window.scrollTo({top: 0, left: 0, behavior: "instant"});
  }, [pageId]);

  const data = useLazyLoadQuery<ViewWikiPageQuery>(
    query,
    {
      wikiId,
      wikiPageId: pageId
    }
  )

  const wikiName = data.wiki?.name;
  if (!wikiName) {
    return (
      <Navigate to={WikiRoutes.WikiHome().href} replace />
    )
  }

  return (
    <WikiPageLayout
      wikiName={wikiName}
      wikiId={data.wiki!.id}
      wiki={data.wiki}
      currentPageId={pageId}
    >
      <WikiPageContent pageId={pageId} wikiId={wikiId} wikiPage={data.wikiPageById}/>
    </WikiPageLayout>
  );
}
