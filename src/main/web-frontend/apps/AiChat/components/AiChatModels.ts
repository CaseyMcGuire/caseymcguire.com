import type {AiChatModelInput} from "__generated__/relay/AiChatConversationSendMessageSubscription.graphql";
import type {AiChatModel} from "__generated__/relay/AiChatPageQuery.graphql";

export type KnownAiChatModel = Exclude<AiChatModel, '%future added value'>

type ModelDetails = {
  label: string,
  input: AiChatModelInput,
}

const DEFAULT_MODEL: KnownAiChatModel = 'CLAUDE_SONNET_5_6'

const MODELS: Record<KnownAiChatModel, ModelDetails> = {
  CLAUDE_FABLE_5_2: {label: 'Claude Fable 5.2', input: {claudeFable5_2: {}}},
  CLAUDE_OPUS_5_6: {label: 'Claude Opus 5.6', input: {claudeOpus5_6: {}}},
  CLAUDE_SONNET_5_6: {label: 'Claude Sonnet 5.6', input: {claudeSonnet5_6: {}}},
  CLAUDE_HAIKU_5_5: {label: 'Claude Haiku 5.5', input: {claudeHaiku5_5: {}}},
  GPT_6_2_SOL: {label: 'GPT-6.2 Sol', input: {gpt6_2Sol: {}}},
  GPT_6_3_ASTRA: {label: 'GPT-6.3 Astra', input: {gpt6_3Astra: {}}},
  GEMINI_4_CARBON: {label: 'Gemini 4 Carbon', input: {gemini4Carbon: {}}},
  GEMINI_4_NEON: {label: 'Gemini 4 Neon', input: {gemini4Neon: {}}},
  GEMINI_HELIUM: {label: 'Gemini Helium', input: {geminiHelium: {}}},
}

export function isKnownAiChatModel(model: string): model is KnownAiChatModel {
  return model in MODELS
}

export function getAiChatModelLabel(model: KnownAiChatModel): string {
  return MODELS[model].label
}

export function getAiChatModelInput(model: KnownAiChatModel): AiChatModelInput {
  return MODELS[model].input
}

export function chooseStartingModel(
  lastUsedModel: string | null,
  availableModels: ReadonlyArray<KnownAiChatModel>,
): KnownAiChatModel | null {
  const lastUsedAndAvailable = availableModels.find(model => model === lastUsedModel)
  if (lastUsedAndAvailable) {
    return lastUsedAndAvailable
  }

  if (availableModels.includes(DEFAULT_MODEL)) {
    return DEFAULT_MODEL
  }

  return availableModels[0] ?? null
}
