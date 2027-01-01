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
  },
  messageColumn: {
    display: 'flex',
    flexDirection: 'column',
    alignItems: 'flex-start',
    maxWidth: '75%',
  },
  message: {
    maxWidth: '100%',
    minWidth: 0,
    boxSizing: 'border-box',
    padding: 8,
    fontSize: 14,
    fontFamily: '"Noto Sans", sans-serif',
  },
  aiMessage: {
    backgroundColor: 'rgb(243, 244, 246)',
    borderRadius: 8,
    padding: 8,
  },
  userMessage: {
    backgroundColor: 'rgb(229, 231, 235)',
    borderRadius: 8,
  },
  modelMarker: {
    marginTop: 4,
    marginLeft: 8,
    fontSize: 11,
    fontFamily: '"Noto Sans", sans-serif',
    color: '#a3a3a3',
  },
})

export default function AiChatMessageBubble(props: Props) {
  return (
    <div sx={[
      styles.messageContainer,
      props.role === 'USER' ? styles.userMessageContainer : styles.aiMessageContainer
    ]}>
      <div sx={styles.messageColumn}>
        {props.thinkingSummary && <AiChatThinkingSummary summary={props.thinkingSummary} isInProgress={false} />}

        <div sx={[
          styles.message,
          props.role === 'USER' ? styles.userMessage : styles.aiMessage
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