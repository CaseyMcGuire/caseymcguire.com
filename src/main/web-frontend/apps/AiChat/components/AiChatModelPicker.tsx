import * as stylex from "@stylexjs/stylex";
import {AiChatModelOption} from "apps/AiChat/components/AiChatModels";
import type {AiChatModel} from "__generated__/relay/AiChatPageQuery.graphql";

type Props = {
  options: ReadonlyArray<AiChatModelOption>,
  selectedModel: AiChatModel,
  onSelectModel: (model: AiChatModel) => void,
  disabled?: boolean,
}

const CARET_IMAGE = `url("data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 10 6'%3E%3Cpath d='M1 1l4 4 4-4' fill='none' stroke='%23525252' stroke-width='1.5' stroke-linecap='round' stroke-linejoin='round'/%3E%3C/svg%3E")`

const styles = stylex.create({
  picker: {
    marginRight: 8,
    paddingBlock: 8,
    paddingLeft: 8,
    paddingRight: 28,
    appearance: 'none',
    backgroundImage: CARET_IMAGE,
    backgroundRepeat: 'no-repeat',
    backgroundPosition: 'right 10px center',
    backgroundSize: '10px 6px',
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
    const option = props.options.find(candidate => candidate.model === value)
    if (option == null) {
      throw new Error(`Unknown model: ${value}`)
    }
    props.onSelectModel(option.model)
  }

  return (
    <select
      sx={styles.picker}
      value={props.selectedModel}
      onChange={(e) => selectModel(e.target.value)}
      disabled={props.disabled}
      aria-label="Model"
    >
      {props.options.map(option => (
        <option key={option.model} value={option.model}>{option.label}</option>
      ))}
    </select>
  )
}
