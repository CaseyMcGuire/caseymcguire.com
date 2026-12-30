import {createSpaRouter} from "@spa-kit/react-router";
import {spaRouteDecisionMiddleware} from "utils/SpaRouting";
import * as React from "react";
import {RouterProvider} from "react-router";
import {renderComponent} from "utils/ReactPageUtils";
import LibraryHomePage from "apps/Library/pages/LibraryHomePage";
import LibraryViewAssetPage from "apps/Library/pages/LibraryViewAssetPage";
import {LibraryRoutes} from "__generated__/routes/LibraryRoutes";
import PageWrapper from "components/PageWrapper/PageWrapper";
import UserContextProvider from "components/context/UserContextProvider";

const router = createSpaRouter(LibraryRoutes, {
  LibraryIndex: { render: () => <LibraryHomePage /> },
  ViewAsset: { render: context => <LibraryViewAssetPage {...context} /> },
}, {
  sharedMiddleware: [spaRouteDecisionMiddleware],
});

renderComponent(
  <PageWrapper fallbackComponent={<div>Loading</div>}>
    <UserContextProvider>
      <RouterProvider router={router} />
    </UserContextProvider>
  </PageWrapper>);
