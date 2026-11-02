import {useSpaNavigate} from "@spa-kit/react-router";
import {graphql, useMutation} from "react-relay";
import {useLazyLoadQuery} from "react-relay/hooks";
import {Navigate} from "react-router";
import WikiPageBody from "apps/Wiki/components/WikiPageBody";
import {useMemo, useState} from "react";
import {convertMarkdownToHtml} from "utils/MarkdownUtils";
import {EditWikiPageQuery} from "__generated__/relay/EditWikiPageQuery.graphql";
import * as stylex from "@stylexjs/stylex";
import Button from "components/buttons/Button";
import {EditWikiPageMutation} from "__generated__/relay/EditWikiPageMutation.graphql";
import WikiPageWrapper from "apps/Wiki/components/WikiPageWrapper";
import {WikiRoutes} from "__generated__/routes/WikiRoutes";
import type {EditWikiPageContext} from "__generated__/routes/WikiRoutes";

type Props = EditWikiPageContext;

const styles = stylex.create({
  container: {
    display: "flex",
    flexDirection: "row",
    marginTop: 12
  },
  textAreaContainer: {
    padding: 12,
    flexGrow: 1,
    borderRightStyle: 'solid',
    borderRightWidth: 1,
    borderColor: 'rgb(192,194,197)',
    maxWidth: 800,
  },
  textArea: {
    width: "100%",
    height: "100%",
    resize: 'none',
    outline: 'none',
    borderColor: 'rgb(192,194,197)',
    borderRadius: 5,
    padding: 4
  },
  nameInputContainer: {
    marginBottom: 8
  },
  nameInput: {
    borderColor: 'rgb(192,194,197)',
    borderWidth: '1px',
    borderStyle: 'solid',
    borderRadius: 5,
    width: '100%',
    padding: 5
  },
  bodyContainer: {
    padding: 12
  },
  buttonContainer: {
    marginTop: 8,
    display: "flex",
    flexDirection: "row",
    justifyContent: "flex-end"
  }
})

export default function EditWikiPage(props: Props) {
  const {wikiId, pageId} = props.params;

  const query = graphql`
    query EditWikiPageQuery(
      $pageId: ID!
      $wikiId: ID!
    ) {
      page: wikiPageById(id: $pageId) {
        id
        name
        content
      }
      wiki: wikiById(id: $wikiId) {
        name
      }
    }
  `;

  const mutation = graphql`
    mutation EditWikiPageMutation(
      $id: ID!,
      $name: String!,
      $contents: String!) {
      updateWikiPageContent(
        pageId: $id,
        name: $name,
        content: $contents
      ) {
        __typename
        ... on SuccessfulUpdateWikiPageContentResponse {
          wikiPage {
            id
            name
            content
          }
        }
        ... on FailedWikiResponse {
          userFacingErrorMessage
        }
      }
    }
  `;

  const navigate = useSpaNavigate();

  const data = useLazyLoadQuery<EditWikiPageQuery>(query, {
    pageId,
    wikiId
  });
  const [commit, isInFlight] = useMutation<EditWikiPageMutation>(mutation);

  const [contents, setContents] = useState(data?.page?.content ?? '');
  const [name, setName] = useState(data?.page?.name ?? '');

  const result = useMemo(() => {
    return convertMarkdownToHtml(contents);
  }, [contents]);

  const handleSaveClick = () => {
    if (isInFlight) {
      return;
    }

    commit({
      variables: {
        id: pageId,
        contents,
        name
      },
      onCompleted: data => {
        switch (data.updateWikiPageContent.__typename) {
          case 'SuccessfulUpdateWikiPageContentResponse':
            setContents(data.updateWikiPageContent.wikiPage.content);
            navigate(WikiRoutes.WikiPage({ wikiId, pageId }));
            break;
          case 'FailedWikiResponse':
            console.log(data.updateWikiPageContent.userFacingErrorMessage);
        }
      }
    })
  }

  const wikiName = data.wiki?.name
  if (!wikiName) {
    return <Navigate to={WikiRoutes.WikiHome().href} replace />;
  }

  return (
    <WikiPageWrapper wikiName={wikiName}>
      <div sx={styles.container}>
        <div sx={styles.textAreaContainer}>
          <div sx={styles.nameInputContainer}>
            <input
              sx={styles.nameInput}
              value={name}
              onChange={event => setName(event.target.value)}
            />
          </div>
          <textarea
            sx={styles.textArea}
            value={contents}
            onChange={event => setContents(event.target.value)}
          />
          <div sx={styles.buttonContainer}>
            <Button
              text="Save"
              onClick={handleSaveClick}
              state={isInFlight ? 'loading' : 'active'}
            />
          </div>
        </div>
        <div sx={styles.bodyContainer}>
          <WikiPageBody pageId={pageId} showEditButton={false} wikiId={wikiId} title={name} html={result.html}/>
        </div>
      </div>
    </WikiPageWrapper>
  )
}
