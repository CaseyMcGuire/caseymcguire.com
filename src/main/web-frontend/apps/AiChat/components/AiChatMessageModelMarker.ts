import type {AiChatMessage_message$data} from "__generated__/relay/AiChatMessage_message.graphql";

type MessageModel = NonNullable<AiChatMessage_message$data['model']>

export function describeMessageModel(model: MessageModel): string | null {
  switch (model.__typename) {
    case 'ClaudeFable5_2MessageModel':
      return joinModelAndEffort('Claude Fable 5.2', model.claudeFable5_2Effort)
    case 'ClaudeOpus5_6MessageModel':
      return joinModelAndEffort('Claude Opus 5.6', model.claudeOpus5_6Effort)
    case 'ClaudeSonnet5_6MessageModel':
      return joinModelAndEffort('Claude Sonnet 5.6', model.claudeSonnet5_6Effort)
    case 'ClaudeHaiku5_5MessageModel':
      return joinModelAndEffort('Claude Haiku 5.5', model.claudeHaiku5_5Effort)
    case 'Gpt6_2SolMessageModel':
      return joinModelAndEffort('GPT-6.2 Sol', model.gpt6_2SolEffort)
    case 'Gpt6_3AstraMessageModel':
      return joinModelAndEffort('GPT-6.3 Astra', model.gpt6_3AstraEffort)
    case 'Gemini4CarbonMessageModel':
      return joinModelAndEffort('Gemini 4 Carbon', model.gemini4CarbonEffort)
    case 'Gemini4NeonMessageModel':
      return joinModelAndEffort('Gemini 4 Neon', model.gemini4NeonEffort)
    case 'GeminiHeliumMessageModel':
      return joinModelAndEffort('Gemini Helium', model.geminiHeliumEffort)
    default:
      return null
  }
}

function joinModelAndEffort(modelLabel: string, effort: string | null | undefined): string {
  if (!effort) {
    return modelLabel
  }
  return `${modelLabel} · ${effort.toLowerCase()}`
}
