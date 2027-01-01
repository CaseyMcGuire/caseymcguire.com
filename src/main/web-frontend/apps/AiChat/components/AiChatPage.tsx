import * as React from "react";
import * as stylex from "@stylexjs/stylex";
import AiChatConversation from "apps/AiChat/components/AiChatConversation";
import AiChatSidebar from "apps/AiChat/components/AiChatSidebar";
import {graphql, readInlineData} from "react-relay";
import {useLazyLoadQuery} from "react-relay/hooks";
import {AiChatPageQuery} from "__generated__/relay/AiChatPageQuery.graphql";
import {AiChatPage_lastUsedModel$key} from "__generated__/relay/AiChatPage_lastUsedModel.graphql";
import {
  chooseStartingModelChoice,
  toAiChatLastUsedModel,
  toAiChatModelOption,
} from "apps/AiChat/components/AiChatModels";

const styles = stylex.create({
  container: {
    height: '100%',
    width: '100%',
    fontFamily: 'Inter, sans-serif',
  },
  sidebar: {
    height: '100%',
    width: '240px',
    position: 'fixed',
    borderRightWidth: '1px',
    borderRightColor: '#E5E5E5',
    borderRightStyle: 'solid',
  },
  content: {
    height: '100%',
    marginLeft: '240px',
  }
});

// Placeholder ID used when no conversation is selected — the messages fragment
// is skipped via @include in that case, so this value is never actually queried.
const PLACEHOLDER_CONVERSATION_ID = "00000000-0000-0000-0000-000000000000"

const query = graphql`
  query AiChatPageQuery($conversationId: ID!, $hasConversation: Boolean!) {
    availableAiChatModels {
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
    aiConversation(id: $conversationId) @include(if: $hasConversation) {
      id
      lastUsedModel {
        ...AiChatPage_lastUsedModel
      }
    }
    ...AiChatSidebar_query
    ...AiChatMessageList_query
      @arguments(conversationId: $conversationId)
      @include(if: $hasConversation)
      @alias(as: "messageList")
  }
`;

const lastUsedModelFragment = graphql`
  fragment AiChatPage_lastUsedModel on AiMessageModel @inline {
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

type Props = {
  conversationId?: string,
}

export default function AiChatPage(props: Props) {
  const hasConversation = props.conversationId != null
  const data = useLazyLoadQuery<AiChatPageQuery>(query, {
    conversationId: props.conversationId ?? PLACEHOLDER_CONVERSATION_ID,
    hasConversation,
  });
  const modelOptions = data.availableAiChatModels.map(toAiChatModelOption)
  const lastUsedModel = readInlineData<AiChatPage_lastUsedModel$key>(
    lastUsedModelFragment,
    data.aiConversation?.lastUsedModel ?? null,
  )
  const startingModelChoice = chooseStartingModelChoice(
    lastUsedModel == null ? null : toAiChatLastUsedModel(lastUsedModel),
    modelOptions,
  )
  if (startingModelChoice == null) {
    throw new Error("No AI chat model is available")
  }

  return (
    <div sx={styles.container}>
      <div sx={styles.sidebar}>
        <AiChatSidebar query={data} />
      </div>
      <div sx={styles.content}>
        <AiChatConversation
          key={props.conversationId ?? 'new'}
          conversationId={props.conversationId}
          query={data.messageList ?? null}
          modelOptions={modelOptions}
          startingModelChoice={startingModelChoice}
        />
      </div>
    </div>
  )
}