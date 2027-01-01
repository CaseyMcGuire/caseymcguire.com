import {Menu} from "@base-ui/react/menu";
import * as stylex from "@stylexjs/stylex";
import type {ReactNode} from "react";

type Props = {
  side: 'top' | 'bottom' | 'inline-end',
  children: ReactNode,
}

const styles = stylex.create({
  positioner: {
    zIndex: 10,
  },
  popup: {
    padding: 4,
    maxHeight: 'var(--available-height)',
    maxWidth: 'var(--available-width)',
    overflowY: 'auto',
    overscrollBehavior: 'contain',
    backgroundColor: '#fff',
    borderWidth: 1,
    borderStyle: 'solid',
    borderColor: '#e5e5e5',
    borderRadius: 12,
    boxShadow: '0 4px 16px rgba(0, 0, 0, 0.10), 0 1px 3px rgba(0, 0, 0, 0.05)',
    fontFamily: '"Noto Sans", sans-serif',
    fontSize: 14,
    lineHeight: '20px',
    color: '#262626',
    outline: 'none',
    userSelect: 'none',
  },
})

/** Positions both menu levels outside their scroll containers. */
export default function DropdownMenuPopup(props: Props) {
  return (
    <Menu.Portal>
      <Menu.Positioner {...stylex.props(styles.positioner)} side={props.side} align="start" sideOffset={8}>
        <Menu.Popup {...stylex.props(styles.popup)}>{props.children}</Menu.Popup>
      </Menu.Positioner>
    </Menu.Portal>
  )
}
