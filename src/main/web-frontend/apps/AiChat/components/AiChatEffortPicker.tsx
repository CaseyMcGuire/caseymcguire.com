import * as stylex from "@stylexjs/stylex";
import {AiChatEffortOption} from "apps/AiChat/components/AiChatModels";

type Props = {
  efforts: ReadonlyArray<AiChatEffortOption>,
  selectedEffort: string | null,
  onSelectEffort: (effort: string | null) => void,
  disabled?: boolean,
}

const DEFAULT_EFFORT_VALUE = ""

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

export default function AiChatEffortPicker(props: Props) {
  const selectEffort = (value: string) => {
    if (value === DEFAULT_EFFORT_VALUE) {
      props.onSelectEffort(null)
      return
    }
    props.onSelectEffort(value)
  }

  return (
    <select
      sx={styles.picker}
      value={props.selectedEffort ?? DEFAULT_EFFORT_VALUE}
      onChange={(e) => selectEffort(e.target.value)}
      disabled={props.disabled}
      aria-label="Effort"
    >
      <option value={DEFAULT_EFFORT_VALUE}>Default Effort</option>
      {props.efforts.map(effort => (
        <option key={effort.value} value={effort.value}>{effort.label}</option>
      ))}
    </select>
  )
}
