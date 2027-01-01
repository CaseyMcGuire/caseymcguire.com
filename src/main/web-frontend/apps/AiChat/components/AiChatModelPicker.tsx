import type {AiChatModelPicker_config$key} from "__generated__/relay/AiChatModelPicker_config.graphql";
import AiChatModelIcon from "apps/AiChat/components/AiChatModelIcon";
import {
  type AiChatModelChoice,
  type AiChatModelSelection,
  formatModelSelection,
  toAiChatModelOption,
} from "apps/AiChat/components/AiChatModels";
import DropdownMenu from "components/menu/DropdownMenu";
import {graphql, useFragment} from "react-relay";

type Props = {
  config: AiChatModelPicker_config$key,
  modelSelection: AiChatModelSelection,
  onChange: (choice: AiChatModelChoice) => void,
  disabled?: boolean,
}

export default function AiChatModelPicker(props: Props) {
  const config = useFragment(
    graphql`
      fragment AiChatModelPicker_config on AiChatConfig {
        modelGroups {
          provider
          label
          models {
            ...AiChatModels_option
          }
        }
      }
    `,
    props.config,
  )

  return (
    <DropdownMenu
      label="Model and effort"
      icon={<AiChatModelIcon provider={props.modelSelection.provider} />}
      trigger={formatModelSelection(props.modelSelection)}
      side="top"
      disabled={props.disabled}
    >
      {config.modelGroups.map(group => (
        <DropdownMenu.Group key={group.provider} label={group.label}>
          {group.models.map(model => {
            const option = toAiChatModelOption(model)
            const isSelected = option.model === props.modelSelection.option.model
            const selectEffort = (effort: string) => props.onChange({model: option.model, effort})

            return (
              <DropdownMenu.Submenu
                key={option.model}
                icon={<AiChatModelIcon provider={group.provider} />}
                label={option.label}
                selected={isSelected}
                onSelect={() => selectEffort(option.defaultEffort)}
              >
                <DropdownMenu.RadioGroup
                  label="Effort"
                  options={option.efforts}
                  value={isSelected ? props.modelSelection.effort : null}
                  onSelect={selectEffort}
                />
              </DropdownMenu.Submenu>
            )
          })}
        </DropdownMenu.Group>
      ))}
    </DropdownMenu>
  )
}
