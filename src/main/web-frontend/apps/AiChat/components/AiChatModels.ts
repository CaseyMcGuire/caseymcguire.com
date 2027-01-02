import type {AiChatModelInput} from "__generated__/relay/useSendAiChatMessageSubscription.graphql";
import type {AiChatModel, AiChatModels_config$data, AiChatModels_config$key, AiChatProvider} from "__generated__/relay/AiChatModels_config.graphql";
import type {AiChatModels_option$key} from "__generated__/relay/AiChatModels_option.graphql";
import type {AiChatModels_lastUsedModel$key} from "__generated__/relay/AiChatModels_lastUsedModel.graphql";
import {graphql, readInlineData} from "react-relay";

const configFragment = graphql`
  fragment AiChatModels_config on AiChatConfig @inline {
    defaultModel
    modelGroups {
      provider
      models {
        model
        ...AiChatModels_option
      }
    }
  }
`;

const lastUsedModelFragment = graphql`
  fragment AiChatModels_lastUsedModel on AiMessageModel @inline {
    __typename
    ... on ClaudeFable5_2MessageModel {
      claudeFable5_2Effort: effort
    }
    ... on ClaudeOpus5_6MessageModel {
      claudeOpus5_6Effort: effort
    }
    ... on ClaudeSonnet5_6MessageModel {
      claudeSonnet5_6Effort: effort
    }
    ... on ClaudeHaiku5_5MessageModel {
      claudeHaiku5_5Effort: effort
    }
    ... on Gpt6_2SolMessageModel {
      gpt6_2SolEffort: reasoningEffort
    }
    ... on Gpt6_3AstraMessageModel {
      gpt6_3AstraEffort: reasoningEffort
    }
    ... on Gemini4CarbonMessageModel {
      gemini4CarbonEffort: thinkingLevel
    }
    ... on Gemini4NeonMessageModel {
      gemini4NeonEffort: thinkingLevel
    }
    ... on GeminiHeliumMessageModel {
      geminiHeliumEffort: thinkingLevel
    }
  }
`;

const optionFragment = graphql`
  fragment AiChatModels_option on AiChatModelOption @inline {
    __typename
    ... on ClaudeFable5_2Option {
      model
      label
      claudeFable5_2Efforts: efforts {
        value
        label
      }
      claudeFable5_2DefaultEffort: defaultEffort
    }
    ... on ClaudeOpus5_6Option {
      model
      label
      claudeOpus5_6Efforts: efforts {
        value
        label
      }
      claudeOpus5_6DefaultEffort: defaultEffort
    }
    ... on ClaudeSonnet5_6Option {
      model
      label
      claudeSonnet5_6Efforts: efforts {
        value
        label
      }
      claudeSonnet5_6DefaultEffort: defaultEffort
    }
    ... on ClaudeHaiku5_5Option {
      model
      label
      claudeHaiku5_5Efforts: efforts {
        value
        label
      }
      claudeHaiku5_5DefaultEffort: defaultEffort
    }
    ... on Gpt6_2SolOption {
      model
      label
      gpt6_2SolEfforts: reasoningEfforts {
        value
        label
      }
      gpt6_2SolDefaultEffort: defaultReasoningEffort
    }
    ... on Gpt6_3AstraOption {
      model
      label
      gpt6_3AstraEfforts: reasoningEfforts {
        value
        label
      }
      gpt6_3AstraDefaultEffort: defaultReasoningEffort
    }
    ... on Gemini4CarbonOption {
      model
      label
      gemini4CarbonEfforts: thinkingLevels {
        value
        label
      }
      gemini4CarbonDefaultEffort: defaultThinkingLevel
    }
    ... on Gemini4NeonOption {
      model
      label
      gemini4NeonEfforts: thinkingLevels {
        value
        label
      }
      gemini4NeonDefaultEffort: defaultThinkingLevel
    }
    ... on GeminiHeliumOption {
      model
      label
      geminiHeliumEfforts: thinkingLevels {
        value
        label
      }
      geminiHeliumDefaultEffort: defaultThinkingLevel
    }
  }
`;

type AiChatEffortOption = {
  readonly value: string,
  readonly label: string,
}

type AiChatModelOption = {
  model: AiChatModel,
  label: string,
  efforts: ReadonlyArray<AiChatEffortOption>,
  defaultEffort: string,
  buildInput: (effort: string) => AiChatModelInput,
}

export type AiChatModelChoice = {
  model: AiChatModel,
  effort: string,
}

export type AiChatLastUsedModel = {
  model: AiChatModel,
  effort: string | null, // null when the reply was written before every choice named an effort
}

export type AiChatModelSelection = {
  provider: AiChatProvider,
  option: AiChatModelOption,
  effort: string,
}

export function toAiChatModelOption(key: AiChatModels_option$key): AiChatModelOption {
  const option = readInlineData<AiChatModels_option$key>(optionFragment, key)
  switch (option.__typename) {
    case 'ClaudeFable5_2Option':
      return buildOption(option, option.claudeFable5_2Efforts, option.claudeFable5_2DefaultEffort,
        effort => ({claudeFable5_2: {effort}}))
    case 'ClaudeOpus5_6Option':
      return buildOption(option, option.claudeOpus5_6Efforts, option.claudeOpus5_6DefaultEffort,
        effort => ({claudeOpus5_6: {effort}}))
    case 'ClaudeSonnet5_6Option':
      return buildOption(option, option.claudeSonnet5_6Efforts, option.claudeSonnet5_6DefaultEffort,
        effort => ({claudeSonnet5_6: {effort}}))
    case 'ClaudeHaiku5_5Option':
      return buildOption(option, option.claudeHaiku5_5Efforts, option.claudeHaiku5_5DefaultEffort,
        effort => ({claudeHaiku5_5: {effort}}))
    case 'Gpt6_2SolOption':
      return buildOption(option, option.gpt6_2SolEfforts, option.gpt6_2SolDefaultEffort,
        reasoningEffort => ({gpt6_2Sol: {reasoningEffort}}))
    case 'Gpt6_3AstraOption':
      return buildOption(option, option.gpt6_3AstraEfforts, option.gpt6_3AstraDefaultEffort,
        reasoningEffort => ({gpt6_3Astra: {reasoningEffort}}))
    case 'Gemini4CarbonOption':
      return buildOption(option, option.gemini4CarbonEfforts, option.gemini4CarbonDefaultEffort,
        thinkingLevel => ({gemini4Carbon: {thinkingLevel}}))
    case 'Gemini4NeonOption':
      return buildOption(option, option.gemini4NeonEfforts, option.gemini4NeonDefaultEffort,
        thinkingLevel => ({gemini4Neon: {thinkingLevel}}))
    case 'GeminiHeliumOption':
      return buildOption(option, option.geminiHeliumEfforts, option.geminiHeliumDefaultEffort,
        thinkingLevel => ({geminiHelium: {thinkingLevel}}))
    default:
      throw new Error(`${option.__typename} is a model option this page does not know how to use`)
  }
}

function buildOption<Effort extends string>(
  option: {readonly model: AiChatModel, readonly label: string},
  efforts: ReadonlyArray<{readonly value: Effort, readonly label: string}>,
  defaultEffort: Effort,
  buildInputForEffort: (effort: Effort) => AiChatModelInput,
): AiChatModelOption {
  return {
    model: option.model,
    label: option.label,
    efforts,
    defaultEffort,
    buildInput: (effort) => buildInputForEffort(findAcceptedEffort(efforts, effort)),
  }
}

function findAcceptedEffort<Effort extends string>(
  acceptedEfforts: ReadonlyArray<{readonly value: Effort}>,
  effort: string,
): Effort {
  const acceptedEffort = acceptedEfforts.find(accepted => accepted.value === effort)
  if (acceptedEffort == null) {
    throw new Error(`The model does not accept the effort ${effort}`)
  }

  return acceptedEffort.value
}

export function formatModelSelection(modelSelection: AiChatModelSelection): string {
  const {option, effort} = modelSelection
  const effortLabel = option.efforts.find(accepted => accepted.value === effort)?.label
  return formatModelMarker(option.label, effortLabel)
}

export function formatModelMarker(modelLabel: string, effortLabel: string | null | undefined): string {
  if (!effortLabel) {
    return modelLabel
  }
  return `${modelLabel} · ${effortLabel}`
}

export function toAiChatLastUsedModel(key: AiChatModels_lastUsedModel$key): AiChatLastUsedModel | null {
  const lastUsedModel = readInlineData<AiChatModels_lastUsedModel$key>(lastUsedModelFragment, key)

  switch (lastUsedModel.__typename) {
    case 'ClaudeFable5_2MessageModel':
      return {model: 'CLAUDE_FABLE_5_2', effort: lastUsedModel.claudeFable5_2Effort ?? null}
    case 'ClaudeOpus5_6MessageModel':
      return {model: 'CLAUDE_OPUS_5_6', effort: lastUsedModel.claudeOpus5_6Effort ?? null}
    case 'ClaudeSonnet5_6MessageModel':
      return {model: 'CLAUDE_SONNET_5_6', effort: lastUsedModel.claudeSonnet5_6Effort ?? null}
    case 'ClaudeHaiku5_5MessageModel':
      return {model: 'CLAUDE_HAIKU_5_5', effort: lastUsedModel.claudeHaiku5_5Effort ?? null}
    case 'Gpt6_2SolMessageModel':
      return {model: 'GPT_6_2_SOL', effort: lastUsedModel.gpt6_2SolEffort ?? null}
    case 'Gpt6_3AstraMessageModel':
      return {model: 'GPT_6_3_ASTRA', effort: lastUsedModel.gpt6_3AstraEffort ?? null}
    case 'Gemini4CarbonMessageModel':
      return {model: 'GEMINI_4_CARBON', effort: lastUsedModel.gemini4CarbonEffort ?? null}
    case 'Gemini4NeonMessageModel':
      return {model: 'GEMINI_4_NEON', effort: lastUsedModel.gemini4NeonEffort ?? null}
    case 'GeminiHeliumMessageModel':
      return {model: 'GEMINI_HELIUM', effort: lastUsedModel.geminiHeliumEffort ?? null}
    case '%other':
      return null
  }
}

export function resolveModelSelection(
  configKey: AiChatModels_config$key,
  choice: AiChatLastUsedModel | null,
): AiChatModelSelection | null {
  const config = readInlineData<AiChatModels_config$key>(configFragment, configKey)

  const preferred = choice == null ? null : findModel(config, choice.model)
  if (preferred != null && choice != null) {
    const acceptedEffort = preferred.option.efforts.find(effort => effort.value === choice.effort)
    return {
      ...preferred,
      effort: acceptedEffort?.value ?? preferred.option.defaultEffort,
    }
  }

  const fallback = config.defaultModel == null ? null : findModel(config, config.defaultModel)
  if (fallback == null) {
    return null
  }
  return {...fallback, effort: fallback.option.defaultEffort}
}

function findModel(config: AiChatModels_config$data, model: AiChatModel) {
  for (const group of config.modelGroups) {
    const match = group.models.find(option => option.model === model)
    if (match != null) {
      return {provider: group.provider, option: toAiChatModelOption(match)}
    }
  }
  return null
}
