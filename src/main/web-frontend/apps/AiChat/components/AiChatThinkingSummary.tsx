import * as stylex from "@stylexjs/stylex";
import {ChevronDown, ChevronRight} from "lucide-react";
import {useState} from "react";
import AiChatMessageMarkdown from "apps/AiChat/components/AiChatMessageMarkdown";

const styles = stylex.create({
  container: {
    maxWidth: '100%',
    marginBottom: 4,
    fontFamily: '"Noto Sans", sans-serif',
  },
  toggle: {
    display: 'flex',
    alignItems: 'center',
    gap: 2,
    padding: 4,
    borderWidth: 0,
    backgroundColor: 'transparent',
    fontSize: 12,
    fontFamily: 'inherit',
    color: {
      default: '#737373',
      ':hover': '#404040',
    },
    cursor: 'pointer',
  },
  summary: {
    marginLeft: 10,
    paddingLeft: 10,
    borderLeftWidth: 2,
    borderLeftStyle: 'solid',
    borderLeftColor: '#E5E5E5',
    fontSize: 13,
    color: '#525252',
  },
});

type Props = {
  summary: string,
  isInProgress: boolean,
};

export default function AiChatThinkingSummary(props: Props) {
  const [isOpenByChoice, setIsOpenByChoice] = useState<boolean | null>(null)
  const isOpen = isOpenByChoice ?? props.isInProgress

  return (
    <div sx={styles.container}>
      <button type="button" sx={styles.toggle} aria-expanded={isOpen} onClick={() => setIsOpenByChoice(!isOpen)}>
        {isOpen ? <ChevronDown size={14} /> : <ChevronRight size={14} />}
        {props.isInProgress ? 'Thinking…' : 'Thinking'}
      </button>

      {isOpen && (
        <div sx={styles.summary}>
          <AiChatMessageMarkdown markdown={props.summary} />
        </div>
      )}
    </div>
  )
}
