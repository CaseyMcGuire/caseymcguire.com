import type {AiChatModelInput} from "__generated__/relay/AiChatConversationSendMessageSubscription.graphql";
import type {AiChatModel, AiChatPageQuery$data} from "__generated__/relay/AiChatPageQuery.graphql";
import type {AiChatPage_lastUsedModel$data} from "__generated__/relay/AiChatPage_lastUsedModel.graphql";

type FetchedModelOption = AiChatPageQuery$data['availableAiChatModels'][number]

export type AiChatEffortOption = {
  readonly value: string,
  readonly label: string,
}

export type AiChatModelOption = {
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

const DEFAULT_MODEL: AiChatModel = 'GPT_6_3_ASTRA'

export function toAiChatModelOption(option: FetchedModelOption): AiChatModelOption {
  switch (option.__typename) {
    case 'ClaudeFable5_2Option':
      return buildOption(option, option.claudeFable5_2Efforts, option.claudeFable5_2DefaultEffort, effort => ({claudeFable5_2: {effort}}))
    case 'ClaudeOpus5_6Option':
      return buildOption(option, option.claudeOpus5_6Efforts, option.claudeOpus5_6DefaultEffort, effort => ({claudeOpus5_6: {effort}}))
    case 'ClaudeSonnet5_6Option':
      return buildOption(option, option.claudeSonnet5_6Efforts, option.claudeSonnet5_6DefaultEffort, effort => ({claudeSonnet5_6: {effort}}))
    case 'ClaudeHaiku5_5Option':
      return buildOption(option, option.claudeHaiku5_5Efforts, option.claudeHaiku5_5DefaultEffort, effort => ({claudeHaiku5_5: {effort}}))
    case 'Gpt6_2SolOption':
      return buildOption(option, option.gpt6_2SolEfforts, option.gpt6_2SolDefaultEffort, reasoningEffort => ({gpt6_2Sol: {reasoningEffort}}))
    case 'Gpt6_3AstraOption':
      return buildOption(option, option.gpt6_3AstraEfforts, option.gpt6_3AstraDefaultEffort, reasoningEffort => ({gpt6_3Astra: {reasoningEffort}}))
    case 'Gemini4CarbonOption':
      return buildOption(option, option.gemini4CarbonEfforts, option.gemini4CarbonDefaultEffort, thinkingLevel => ({gemini4Carbon: {thinkingLevel}}))
    case 'Gemini4NeonOption':
      return buildOption(option, option.gemini4NeonEfforts, option.gemini4NeonDefaultEffort, thinkingLevel => ({gemini4Neon: {thinkingLevel}}))
    case 'GeminiHeliumOption':
      return buildOption(option, option.geminiHeliumEfforts, option.geminiHeliumDefaultEffort, thinkingLevel => ({geminiHelium: {thinkingLevel}}))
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

export function findEffortLabel(option: AiChatModelOption, effort: string): string | null {
  const acceptedEffort = option.efforts.find(accepted => accepted.value === effort)
  return acceptedEffort?.label ?? null
}

export function getOption(
  options: ReadonlyArray<AiChatModelOption>,
  model: AiChatModel,
): AiChatModelOption {
  const option = options.find(candidate => candidate.model === model)
  if (option == null) {
    throw new Error(`${model} is not an available model`)
  }

  return option
}

export function formatModelMarker(modelLabel: string, effortLabel: string | null | undefined): string {
  if (!effortLabel) {
    return modelLabel
  }
  return `${modelLabel} · ${effortLabel}`
}

export function toAiChatLastUsedModel(lastUsedModel: AiChatPage_lastUsedModel$data): AiChatLastUsedModel | null {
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

export function chooseStartingModelChoice(
  lastUsedModel: AiChatLastUsedModel | null,
  options: ReadonlyArray<AiChatModelOption>,
): AiChatModelChoice | null {
  const lastUsedOption = options.find(option => option.model === lastUsedModel?.model)
  if (lastUsedModel != null && lastUsedOption != null) {
    const isLastUsedEffortAccepted = lastUsedOption.efforts.some(effort => effort.value === lastUsedModel.effort)

    return {
      model: lastUsedOption.model,
      effort: isLastUsedEffortAccepted && lastUsedModel.effort != null
        ? lastUsedModel.effort
        : lastUsedOption.defaultEffort,
    }
  }

  const startingOption = options.find(option => option.model === DEFAULT_MODEL) ?? options[0]
  if (startingOption == null) {
    return null
  }

  return {model: startingOption.model, effort: startingOption.defaultEffort}
}
