import {useSpaNavigate} from "@spa-kit/react-router";
import PostCreationContainer from "apps/MainApp/pages/Posts/components/PostCreationContainer";
import * as React from "react";
import * as CreateOrEditPostMutation from "apps/MainApp/mutations/CreateOrEditPostMutation";

import {graphql, QueryRenderer} from "react-relay";
import {EditPostPageQuery} from "__generated__/relay/EditPostPageQuery.graphql";
import Page from "apps/MainApp/components/Page";
import {Navigate} from "react-router";
import {useLazyLoadQuery} from "react-relay/hooks";
import {CaseyMcGuireRoutes} from "__generated__/routes/CaseyMcGuireRoutes";
import type {EditPostContext} from "__generated__/routes/CaseyMcGuireRoutes";

type Props = EditPostContext;

export default function EditPostPage(props: Props) {
  const id = Number(props.params.id);
  if (!Number.isInteger(id)) {
    return <Navigate to={CaseyMcGuireRoutes.NotFound().href} replace />;
  }
  return <EditPostPageImpl id={id} />
}

function EditPostPageImpl(props: {id: number}) {
    const query = graphql`
      query EditPostPageQuery($postId: Int!) {
        post(id: $postId) {
          title
          contents
        }
      }
    `

  const navigate = useSpaNavigate();
  const id = props.id;
  const response = useLazyLoadQuery<EditPostPageQuery>(query, {
    postId: id
  });
  const title = response.post?.title;
  const contents = response.post?.contents;
  return (
    <Page>
      <div>
        <PostCreationContainer title={title} content={contents} onSubmit={(title, content) => {
          CreateOrEditPostMutation.commit(id, title, content, (id: number | null | undefined) => {
            if (id == null) {
              console.log("error... ")
            }
            else {
              navigate(CaseyMcGuireRoutes.ViewPost({ id: String(id) }))
            }
          })
        }}/>
      </div>
    </Page>
  )
}
