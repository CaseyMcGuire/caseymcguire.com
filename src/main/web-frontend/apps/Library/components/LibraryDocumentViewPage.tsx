import * as React from "react";
import {Suspense, useState} from "react";
import * as stylex from "@stylexjs/stylex";
import {SpaLink} from "@spa-kit/react-router";
import {Sparkles} from "lucide-react";
import {graphql} from "react-relay";
import {Group, Panel} from "react-resizable-panels";
import {useLazyLoadQuery} from "react-relay/hooks";
import LibraryBackLink from "apps/Library/components/LibraryBackLink";
import LibraryDocumentChatPanel from "apps/Library/components/chat/LibraryDocumentChatPanel";
import LibraryDocumentChatSeparator from "apps/Library/components/chat/LibraryDocumentChatSeparator";
import PdfViewer from "apps/Library/components/pdf/PdfViewer";
import {TableOfContentsEntry} from "apps/Library/components/tableOfContentsRows";
import {LibraryDocumentViewPageQuery} from "__generated__/relay/LibraryDocumentViewPageQuery.graphql";
import {LibraryRoutes} from "__generated__/routes/LibraryRoutes";
import IconButton from "components/buttons/IconButton";
import AdminComponentGating from "components/gating/AdminComponentGating";

const styles = stylex.create({
  page: {
    display: 'flex',
    flexDirection: 'column',
    height: '100vh',
    fontFamily: 'Inter, sans-serif',
  },
  header: {
    display: 'flex',
    alignItems: 'baseline',
    gap: 16,
    paddingHorizontal: 24,
    paddingVertical: 12,
    borderBottomWidth: 1,
    borderBottomStyle: 'solid',
    borderBottomColor: '#E5E5E5',
  },
  name: {
    margin: 0,
    fontSize: 16,
    fontWeight: 'bold',
    overflow: 'hidden',
    textOverflow: 'ellipsis',
    whiteSpace: 'nowrap',
  },
  editLink: {
    flexShrink: 0,
    marginLeft: 'auto',
    fontSize: 14,
    color: '#2563EB',
    textDecoration: 'none',
  },
  body: {
    flexGrow: 1,
    minHeight: 0,
  },
  document: {
    display: 'flex',
    flexDirection: 'column',
    height: '100%',
    minHeight: 0,
  },
  chat: {
    height: '100%',
    minHeight: 0,
  },
  message: {
    padding: 24,
    fontSize: 14,
    color: '#525252',
  },
});

const DOCUMENT_MIN_WIDTH = 240
const CHAT_DEFAULT_WIDTH = 420
const CHAT_MIN_WIDTH = 320
const CHAT_MAX_SHARE_OF_PAGE = "70%"

type Props = {
  assetId: string,
}

export default function LibraryDocumentViewPage(props: Props) {
  const data = useLazyLoadQuery<LibraryDocumentViewPageQuery>(
    graphql`
      query LibraryDocumentViewPageQuery($id: ID!) {
        document(id: $id) {
          __typename
          ... on SuccessfulDocumentResponse {
            document {
              displayName
              viewUrl
              tableOfContents
            }
          }
          ... on DocumentNotFoundResponse {
            userFacingErrorMessage
          }
        }
      }
    `,
    {id: props.assetId},
    {fetchPolicy: 'network-only'},
  )

  const [isChatOpen, setIsChatOpen] = useState(false)

  const response = data.document

  switch (response.__typename) {
    case 'SuccessfulDocumentResponse':
      return (
        <div sx={styles.page}>
          <div sx={styles.header}>
            <LibraryBackLink to={LibraryRoutes.LibraryIndex()} label="Library" />
            <h1 sx={styles.name}>{response.document.displayName}</h1>

            <SpaLink to={LibraryRoutes.EditAsset({assetId: props.assetId}, {from: 'viewer'})} {...stylex.props(styles.editLink)}>
              Edit
            </SpaLink>
          </div>

          <Group orientation="horizontal" {...stylex.props(styles.body)}>
            <Panel id="document" minSize={DOCUMENT_MIN_WIDTH} {...stylex.props(styles.document)}>
              {response.document.viewUrl != null
                ? (
                  <PdfViewer
                    url={response.document.viewUrl}
                    tableOfContents={response.document.tableOfContents as TableOfContentsEntry[]}
                    toolbarEndActions={(
                      <AdminComponentGating>
                        <IconButton
                          icon={Sparkles}
                          label={isChatOpen ? 'Close chat' : 'Chat'}
                          isActive={isChatOpen}
                          onClick={() => setIsChatOpen(isOpen => !isOpen)}
                        />
                      </AdminComponentGating>
                    )}
                  />
                )
                : <div sx={styles.message}>This file has not finished uploading, so there is nothing to show.</div>}
            </Panel>

            {isChatOpen && (
              <AdminComponentGating>
                <LibraryDocumentChatSeparator />

                <Panel
                  id="chat"
                  defaultSize={CHAT_DEFAULT_WIDTH}
                  minSize={CHAT_MIN_WIDTH}
                  maxSize={CHAT_MAX_SHARE_OF_PAGE}
                  groupResizeBehavior="preserve-pixel-size"
                  {...stylex.props(styles.chat)}
                >
                  <Suspense fallback={null}>
                    <LibraryDocumentChatPanel documentId={props.assetId} />
                  </Suspense>
                </Panel>
              </AdminComponentGating>
            )}
          </Group>
        </div>
      )
    case 'DocumentNotFoundResponse':
      return (
        <div sx={styles.page}>
          <div sx={styles.header}>
            <LibraryBackLink to={LibraryRoutes.LibraryIndex()} label="Library" />
          </div>

          <div sx={styles.message}>{response.userFacingErrorMessage}</div>
        </div>
      )
    default:
      response.__typename satisfies '%other'
      return null
  }
}
