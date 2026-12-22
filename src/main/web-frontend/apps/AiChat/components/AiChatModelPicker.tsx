import * as stylex from "@stylexjs/stylex";
import {getAiChatModelLabel, isKnownAiChatModel, KnownAiChatModel} from "apps/AiChat/components/AiChatModels";

type Props = {
  availableModels: ReadonlyArray<KnownAiChatModel>,
  selectedModel: KnownAiChatModel,
  onSelectModel: (model: KnownAiChatModel) => void,
  disabled?: boolean,
}

const styles = stylex.create({
  picker: {
    marginRight: 8,
    padding: 8,
    borderRadius: 8,
    borderStyle: 'solid',
    borderWidth: 1,
    borderColor: '#ccc',
    backgroundColor: '#fff',
    color: '#525252',
    fontFamily: '"Noto Sans", sans-serif',
    fontSize: 13,
    flexShrink: 0,
  },
})

export default function AiChatModelPicker(props: Props) {
  const selectModel = (value: string) => {
    if (!isKnownAiChatModel(value)) {
      throw new Error(`Unknown model: ${value}`)
    }
    props.onSelectModel(value)
  }

  return (
    <select
      sx={styles.picker}
      value={props.selectedModel}
      onChange={(e) => selectModel(e.target.value)}
      disabled={props.disabled}
      aria-label="Model"
    >
      {props.availableModels.map(model => (
        <option key={model} value={model}>{getAiChatModelLabel(model)}</option>
      ))}
    </select>
  )
}
