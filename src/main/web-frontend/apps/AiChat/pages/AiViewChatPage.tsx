import AiChatPage from "apps/AiChat/components/AiChatPage";
import type {ViewChatContext} from "__generated__/routes/AIChatRoutes";

type Props = ViewChatContext;

export default function AiViewChatPage(props: Props) {
  const {conversationId} = props.params;
  console.log(conversationId)
  return (
    <AiChatPage conversationId={conversationId} />
  )
}
