import * as React from "react";
import * as stylex from "@stylexjs/stylex";
import {LucideIcon} from "lucide-react";

const styles = stylex.create({
  button: {
    display: 'flex',
    alignItems: 'center',
    justifyContent: 'center',
    padding: 4,
    borderWidth: 0,
    borderRadius: 4,
    backgroundColor: {
      default: 'transparent',
      ':hover': '#F0F0F0',
      ':disabled': 'transparent',
    },
    color: '#404040',
    cursor: {
      default: 'pointer',
      ':disabled': 'default',
    },
    opacity: {
      default: 1,
      ':disabled': 0.4,
    },
  },
  active: {
    backgroundColor: {
      default: '#DBEAFE',
      ':hover': '#BFDBFE',
    },
    color: '#2563EB',
  },
});

type Props = {
  icon: LucideIcon,
  label: string,
  isDisabled?: boolean,
  isActive?: boolean,
  onClick: () => void,
}

export default function IconButton(props: Props) {
  const Icon = props.icon

  return (
    <button
      type="button"
      title={props.label}
      aria-label={props.label}
      aria-pressed={props.isActive}
      sx={[styles.button, props.isActive && styles.active]}
      disabled={props.isDisabled}
      onClick={props.onClick}
    >
      <Icon size={20} />
    </button>
  )
}
