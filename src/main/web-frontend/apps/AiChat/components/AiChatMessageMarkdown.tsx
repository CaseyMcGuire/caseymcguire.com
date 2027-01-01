import {convertMarkdownToHtml} from "utils/MarkdownUtils";

type Props = {
  markdown: string,
};

export default function AiChatMessageMarkdown(props: Props) {
  const {html} = convertMarkdownToHtml(props.markdown)

  return <div data-chat-message-contents dangerouslySetInnerHTML={{__html: html}} />
}
