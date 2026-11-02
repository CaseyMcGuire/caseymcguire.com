import {readInlineData} from "react-relay/hooks";
import {createWikiNavigationModel, sidebarFragment} from "apps/Wiki/components/WikiSidebarFragment";
import {WikiSidebarFragment_wiki$key} from "__generated__/relay/WikiSidebarFragment_wiki.graphql";
import {WikiSidebarFolder, WikiSidebarItem, WikiSidebarPage} from "apps/Wiki/models/WikiModels";
import {SpaLink} from "@spa-kit/react-router";
import * as stylex from "@stylexjs/stylex";
import {WikiRoutes} from "__generated__/routes/WikiRoutes";

type Props = {
  wiki: WikiSidebarFragment_wiki$key | null | undefined;
}

const styles = stylex.create({
  container: {
    display: 'flex',
    alignItems: 'center',
    flexDirection: 'column',
    padding: 16,
    alignSelf: 'center',
    width: '100%',
    maxWidth: 360,
    backgroundColor: 'rgb(249, 250, 251)',
    borderRadius: 8,
  },
  title: {
    fontWeight: 800,
    fontSize: 16,
    letterSpacing: '0.04em',
    textTransform: 'uppercase',
    color: 'rgb(107, 114, 128)',
    marginBottom: 10,
  },
  list: {
    listStyleType: 'none',
    paddingLeft: 0,
    margin: 0,
  },
  nestedList: {
    listStyleType: 'none',
    paddingLeft: 16,
    margin: 0,
    borderLeftWidth: 1,
    borderLeftStyle: 'solid',
    borderLeftColor: 'rgb(229, 231, 235)',
  },
  listItem: {
    marginBottom: 8,
    fontSize: 16,
    lineHeight: 1.4,
  },
  folderName: {
    fontWeight: 700,
    color: 'rgb(17, 24, 39)',
    marginBottom: 6,
  },
  link: {
    textDecoration: 'none',
    cursor: 'pointer',
  },
  linkText: {
    color: 'rgb(107, 114, 128)',
    fontWeight: 500,
  },
});

export default function WikiTableOfContents(props: Props) {
  const data = readInlineData(
    sidebarFragment,
    props.wiki
  );

  const navigation = data ? createWikiNavigationModel(data) : null;

  if (!navigation) {
    return null;
  }

  return (
    <div sx={styles.container}>
      <div sx={styles.title}>Table of Contents</div>
      <ul sx={styles.list}>
        {navigation.children.map(item => (
          <WikiTableOfContentsItem key={item.id} item={item} />
        ))}
      </ul>
    </div>
  );
}

function WikiTableOfContentsItem({ item }: { item: WikiSidebarItem }) {
  if (item.type === "WikiSidebarPage") {
    return <WikiTableOfContentsPage page={item} />;
  }
  return <WikiTableOfContentsFolder folder={item} />;
}

function WikiTableOfContentsPage({ page }: { page: WikiSidebarPage }) {
  return (
    <li sx={styles.listItem}>
      <SpaLink
        {...stylex.props(styles.link)}
        to={WikiRoutes.WikiPage({ wikiId: page.wikiId, pageId: page.id })}
      >
        <span sx={styles.linkText}>{page.name}</span>
      </SpaLink>
    </li>
  );
}

function WikiTableOfContentsFolder({ folder }: { folder: WikiSidebarFolder }) {
  return (
    <li sx={styles.listItem}>
      <div sx={styles.folderName}>{folder.name}</div>
      {folder.children.length > 0 && (
        <ol sx={styles.nestedList}>
          {folder.children.map(item => (
            <WikiTableOfContentsItem key={item.id} item={item} />
          ))}
        </ol>
      )}
    </li>
  );
}
