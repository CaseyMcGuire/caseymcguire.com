import {createSpaRouter} from "@spa-kit/react-router";
import {spaRouteDecisionMiddleware} from "utils/SpaRouting";
import {renderComponent} from "utils/ReactPageUtils";
import PageWrapper from "components/PageWrapper/PageWrapper";
import * as React from "react";
import {RouterProvider} from "react-router";
import {WikiRoutes} from "__generated__/routes/WikiRoutes";
import ViewWikiPage from "apps/Wiki/pages/ViewWikiPage";
import EditWikiPage from "apps/Wiki/pages/EditWikiPage";
import UserContextProvider from "components/context/UserContextProvider";
import WikiIndexPage from "apps/Wiki/pages/WikiIndexPage";
import NewWikiPage from "apps/Wiki/pages/NewWikiPage";
import WikiHomePage from "apps/Wiki/pages/WikiHomePage";

const router = createSpaRouter(WikiRoutes, {
  WikiHome: { render: () => <WikiHomePage /> },
  NewWikiPage: { render: () => <NewWikiPage /> },
  WikiIndex: { render: context => <WikiIndexPage {...context} /> },
  WikiPage: { render: context => <ViewWikiPage {...context} /> },
  EditWikiPage: { render: context => <EditWikiPage {...context} /> },
}, {
  sharedMiddleware: [spaRouteDecisionMiddleware],
});

renderComponent(
  <PageWrapper fallbackComponent={<div>Loading</div>}>
    <UserContextProvider>
      <RouterProvider router={router} />
    </UserContextProvider>
  </PageWrapper>
);
