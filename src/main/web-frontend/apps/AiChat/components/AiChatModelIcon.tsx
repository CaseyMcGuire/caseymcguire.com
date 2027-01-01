import * as stylex from "@stylexjs/stylex";
import type {AiChatProvider} from "__generated__/relay/AiChatModelPicker_config.graphql";

const MODEL_ICONS = {
  CHATGPT: '/assets/images/ai/openai.svg',
  CLAUDE: '/assets/images/ai/claude.svg',
  GEMINI: '/assets/images/ai/gemini.svg',
  '%future added value': null,
}

type Props = {
  provider: AiChatProvider,
}

const styles = stylex.create({
  icon: {
    flexShrink: 0,
    pointerEvents: 'none',
  },
  // The OpenAI mark occupies the middle half of its SVG.
  openAI: {
    transform: 'scale(2)',
  },
})

export default function AiChatModelIcon(props: Props) {
  const src = MODEL_ICONS[props.provider]
  if (src == null) {
    return null
  }

  return (
    <img
      sx={[styles.icon, props.provider === 'CHATGPT' && styles.openAI]}
      src={src}
      width={18}
      height={18}
      alt=""
    />
  )
}
