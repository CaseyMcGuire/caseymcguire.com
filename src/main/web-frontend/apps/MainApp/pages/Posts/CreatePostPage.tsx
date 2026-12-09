import {useSpaNavigate} from "@spa-kit/react-router";
import * as React from "react";
import PostCreationContainer from "apps/MainApp/pages/Posts/components/PostCreationContainer";
import {commit} from "apps/MainApp/mutations/CreateOrEditPostMutation";

import Page from "apps/MainApp/components/Page";
import {CaseyMcGuireRoutes} from "__generated__/routes/CaseyMcGuireRoutes";

export default function CreatePostPage() {
  const navigate = useSpaNavigate();
  return (
    <Page>
    <div>
      <PostCreationContainer onSubmit={(title, content) => {
        commit(null, title, content, (id: number | null | undefined) => {
          if (id == null) {
            console.log("error... ")
          }
          else {
            navigate(CaseyMcGuireRoutes.ViewPost({ id: String(id) }))
          }
        })
      }} />
    </div>
    </Page>
  )
}
