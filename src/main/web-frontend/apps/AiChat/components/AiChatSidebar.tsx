import {useSpaNavigate} from "@spa-kit/react-router";
import * as stylex from "@stylexjs/stylex";
import AiChatNewChatButton from "apps/AiChat/components/AiChatNewChatButton";
import {AiChatStyles} from "apps/AiChat/components/AiChatStyles.stylex";
import {graphql, usePaginationFragment} from "react-relay";
import {AiChatSidebar_query$key} from "__generated__/relay/AiChatSidebar_query.graphql";
import {AiChatSidebarPaginationQuery} from "__generated__/relay/AiChatSidebarPaginationQuery.graphql";
import {AIChatRoutes} from "__generated__/routes/AIChatRoutes";

const styles = stylex.create({
  container: {
    display: 'flex',
    flexDirection: 'column',
    justifyContent: 'space-between',
    height: '100%',
    paddingVertical: 4,
  },
  titleContainer: {
    padding: AiChatStyles.sidebarContentInset,
  },
  title: {
    fontSize: 20,
    fontWeight: 'bolder',
  },
  chat: {
    paddingHorizontal: AiChatStyles.sidebarContentInset,
    paddingVertical: 8,
    cursor: 'pointer',
    ':hover': {
      backgroundColor: 'rgb(243, 244, 246)',
    },
    color: '#525252',
    textOverflow: 'ellipsis',
    textWrap: 'nowrap',
    overflow: 'hidden'
  },
  actionInset: {
    marginHorizontal: AiChatStyles.sidebarContentInset,
  },
  loadMore: {
    marginTop: 8,
    cursor: 'pointer',
  },
})

type Props = {
  query: AiChatSidebar_query$key,
}

export default function AiChatSidebar(props: Props) {
  const navigate = useSpaNavigate()
  const {data, loadNext, hasNext, isLoadingNext} = usePaginationFragment<
    AiChatSidebarPaginationQuery,
    AiChatSidebar_query$key
  >(
    graphql`
      fragment AiChatSidebar_query on Query
      @argumentDefinitions(
        first: { type: "Int", defaultValue: 20 }
        after: { type: "String" }
      )
      @refetchable(queryName: "AiChatSidebarPaginationQuery") {
        aiConversations(first: $first, after: $after)
        @connection(key: "AiChatSidebar_aiConversations") {
          edges {
            node {
              id
              title
            }
          }
        }
      }
    `,
    props.query
  )

  const edges = data.aiConversations?.edges ?? []

  return (
    <div sx={styles.container}>
      <div>
        <div sx={styles.titleContainer}>
          <span sx={styles.title}>AI Chat</span>
        </div>
        <div>
          {edges.map(edge => (
            <div
              key={edge?.node?.id}
              sx={styles.chat}
              onClick={() => {
                if (edge?.node?.id) {
                  navigate(AIChatRoutes.ViewChat({ conversationId: edge.node.id }))
                }
              }}
            >
              {edge?.node?.title}
            </div>
          ))}
          {hasNext && (
            <div
              sx={[styles.actionInset, styles.loadMore]}
              onClick={() => {
                if (!isLoadingNext) {
                  loadNext(20)
                }
              }}
            >
              {isLoadingNext ? "Loading…" : "Load more"}
            </div>
          )}
        </div>
      </div>
      <div sx={styles.actionInset}>
        <AiChatNewChatButton />
      </div>
    </div>
  )
}
