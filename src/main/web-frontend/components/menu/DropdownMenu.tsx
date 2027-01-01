import {Menu} from "@base-ui/react/menu";
import * as stylex from "@stylexjs/stylex";
import DropdownMenuPopup from "components/menu/DropdownMenuPopup";
import {Check, ChevronDown, ChevronRight} from "lucide-react";
import {createContext, type ReactNode, useContext, useRef} from "react";

const CloseMenuContext = createContext<(() => void) | null>(null)

const styles = stylex.create({
  trigger: {
    display: 'inline-flex',
    alignItems: 'center',
    gap: 8,
    '@container (max-width: 150px)': {
      justifyContent: 'space-between',
      flexWrap: 'wrap',
    },
    maxWidth: '100%',
    minHeight: {
      default: 34,
      '@media (pointer: coarse)': 44,
    },
    paddingBlock: 8,
    paddingInline: 10,
    backgroundColor: {
      default: '#fff',
      ':hover': '#f5f5f5',
    },
    borderWidth: 1,
    borderStyle: 'solid',
    borderColor: '#ccc',
    borderRadius: 8,
    fontFamily: '"Noto Sans", sans-serif',
    fontSize: 13,
    color: '#404040',
    cursor: {
      default: 'pointer',
      ':disabled': 'not-allowed',
    },
    opacity: {
      default: 1,
      ':disabled': 0.55,
    },
  },
  text: {
    textAlign: 'start',
    overflowWrap: 'anywhere',
  },
  triggerText: {
    '@container (max-width: 150px)': {
      order: 1,
      flexBasis: '100%',
    },
  },
  group: {
    ':not(:first-child)': {
      borderTopWidth: 1,
      borderTopStyle: 'solid',
      borderTopColor: '#e5e5e5',
      marginTop: 4,
      paddingTop: 4,
    },
  },
  label: {
    paddingBlock: 5,
    paddingInline: 10,
    color: '#737373',
    fontSize: 12,
    fontWeight: 600,
  },
  item: {
    display: 'flex',
    alignItems: 'center',
    gap: 8,
    paddingLeft: 10,
    minHeight: {
      default: 34,
      '@media (pointer: coarse)': 44,
    },
    borderRadius: 7,
    ':focus-visible': {
      outlineColor: '#737373',
      outlineStyle: 'solid',
      outlineWidth: 2,
      outlineOffset: -2,
    },
    cursor: 'pointer',
  },
  highlighted: {
    backgroundColor: '#f0f0f0',
  },
  indicator: {
    display: 'flex',
    width: 16,
    flexShrink: 0,
  },
  trailingIcon: {
    display: 'flex',
    alignSelf: 'stretch',
    alignItems: 'center',
    justifyContent: 'flex-end',
    marginLeft: 'auto',
    width: 40,
    paddingRight: 10,
    flexShrink: 0,
  },
  caret: {
    color: '#737373',
  },
})

type Props = {
  label: string,
  trigger: string,
  icon?: ReactNode,
  side?: 'top' | 'bottom',
  disabled?: boolean,
  children: ReactNode,
}

/** A button that opens a menu of grouped choices and nested flyouts. */
export default function DropdownMenu(props: Props) {
  const actions = useRef<Menu.Root.Actions>(null)

  return (
    <Menu.Root actionsRef={actions}>
      <Menu.Trigger
        {...stylex.props(styles.trigger)}
        disabled={props.disabled}
        aria-label={`${props.label}: ${props.trigger}`}
      >
        {props.icon}
        <span sx={[styles.text, styles.triggerText]}>{props.trigger}</span>
        <span sx={styles.indicator}><ChevronDown size={16} /></span>
      </Menu.Trigger>
      <CloseMenuContext value={() => actions.current?.close()}>
        <DropdownMenuPopup side={props.side ?? 'bottom'}>{props.children}</DropdownMenuPopup>
      </CloseMenuContext>
    </Menu.Root>
  )
}

/** Labels a group of related menu items. */
function Group(props: {label: string, children: ReactNode}) {
  return (
    <Menu.Group {...stylex.props(styles.group)}>
      <Menu.GroupLabel {...stylex.props(styles.label)}>{props.label}</Menu.GroupLabel>
      {props.children}
    </Menu.Group>
  )
}

type SubmenuProps = {
  label: string,
  icon?: ReactNode,
  selected: boolean,
  onSelect?: () => void,
  children: ReactNode,
}

/** Clicking the row can select a default while the trailing icon still opens the submenu. */
function Submenu(props: SubmenuProps) {
  const closeMenu = useContext(CloseMenuContext)
  const trailingIcon = useRef<HTMLSpanElement>(null)

  const handleClick: Menu.SubmenuTrigger.Props['onClick'] = event => {
    const clickedIcon = event.target instanceof Node && trailingIcon.current?.contains(event.target)
    if (!props.onSelect || clickedIcon) {
      return
    }

    event.preventBaseUIHandler()
    props.onSelect()
    closeMenu?.()
  }

  return (
    <Menu.SubmenuRoot>
      <Menu.SubmenuTrigger
        aria-current={props.selected}
        onClick={handleClick}
        className={state => stylex.props(
          styles.item,
          (state.highlighted || state.open) && styles.highlighted,
        ).className}
      >
        {props.icon}
        <span sx={styles.text}>{props.label}</span>
        <span ref={trailingIcon} sx={[styles.trailingIcon, !props.selected && styles.caret]}>
          {props.selected ? <Check size={16} /> : <ChevronRight size={16} />}
        </span>
      </Menu.SubmenuTrigger>
      <DropdownMenuPopup side="inline-end">{props.children}</DropdownMenuPopup>
    </Menu.SubmenuRoot>
  )
}

type RadioGroupProps = {
  label: string,
  options: ReadonlyArray<{value: string, label: string}>,
  value: string | null,
  onSelect: (value: string) => void,
}

/** Shows a check next to the current value and closes the menu on selection. */
function RadioGroup(props: RadioGroupProps) {
  return (
    <Menu.RadioGroup value={props.value}>
      <Menu.GroupLabel {...stylex.props(styles.label)}>{props.label}</Menu.GroupLabel>
      {props.options.map(option => (
        <Menu.RadioItem
          key={option.value}
          value={option.value}
          closeOnClick
          onClick={() => props.onSelect(option.value)}
          className={state => stylex.props(styles.item, state.highlighted && styles.highlighted).className}
        >
          <span sx={styles.text}>{option.label}</span>
          <span sx={styles.trailingIcon}>
            <Menu.RadioItemIndicator render={<Check size={16} />} />
          </span>
        </Menu.RadioItem>
      ))}
    </Menu.RadioGroup>
  )
}

DropdownMenu.Group = Group
DropdownMenu.Submenu = Submenu
DropdownMenu.RadioGroup = RadioGroup
