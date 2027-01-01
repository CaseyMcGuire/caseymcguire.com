import * as stylex from "@stylexjs/stylex";
import AiChatMessageMarkdown from "apps/AiChat/components/AiChatMessageMarkdown";
import AiChatThinkingSummary from "apps/AiChat/components/AiChatThinkingSummary";

type Props = {
  role: 'USER' | 'ASSISTANT' | 'SYSTEM' | 'TOOL' | '%future added value',
  content: string,
  thinkingSummary?: string | null,
  modelMarker?: string | null,
};

const styles = stylex.create({
  messageContainer: {
    display: 'flex',
    width: '100%',
    marginBlock: 12
  },
  aiMessageContainer: {
    justifyContent: 'flex-start'
  },
  userMessageContainer: {
    justifyContent: 'flex-end',
    marginBottom: 24,
  },
  messageColumn: {
    display: 'flex',
    flexDirection: 'column',
    alignItems: 'flex-start',
  },
  aiMessageColumn: {
    width: '100%',
    minWidth: 0,
    paddingBottom: 16,
    borderBottomWidth: 1,
    borderBottomStyle: 'solid',
    borderBottomColor: '#e5e7eb',
  },
  userMessageColumn: {
    maxWidth: '75%',
  },
  message: {
    maxWidth: '100%',
    minWidth: 0,
    boxSizing: 'border-box',
    fontSize: 14,
    fontFamily: '"Noto Sans", sans-serif',
  },
  aiMessage: {
    width: '100%',
  },
  userMessage: {
    backgroundColor: 'rgb(229, 231, 235)',
    borderRadius: 8,
    padding: 8,
  },
  modelMarker: {
    marginTop: 4,
    fontSize: 11,
    fontFamily: '"Noto Sans", sans-serif',
    color: '#a3a3a3',
  },
})

export default function AiChatMessageBubble(props: Props) {
  const isFromUser = props.role === 'USER'

  return (
    <div sx={[
      styles.messageContainer,
      isFromUser ? styles.userMessageContainer : styles.aiMessageContainer
    ]}>
      <div sx={[
        styles.messageColumn,
        isFromUser ? styles.userMessageColumn : styles.aiMessageColumn
      ]}>
        {props.thinkingSummary && <AiChatThinkingSummary summary={props.thinkingSummary} isInProgress={false} />}

        <div sx={[
          styles.message,
          isFromUser ? styles.userMessage : styles.aiMessage
        ]}
        >
          {props.role === 'ASSISTANT'
            ? <AiChatMessageMarkdown markdown={props.content} />
            : props.content}
        </div>
        {props.modelMarker && <div sx={styles.modelMarker}>{props.modelMarker}</div>}
      </div>
    </div>
  )
}