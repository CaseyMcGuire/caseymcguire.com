import {createSpaRouter} from "@spa-kit/react-router";
import {RouterProvider} from "react-router";
import MainAppRoutes from "apps/MainApp/router/MainAppRoutes";
import {CaseyMcGuireRoutes} from "__generated__/routes/CaseyMcGuireRoutes";
import {spaRouteDecisionMiddleware} from "utils/SpaRouting";

const router = createSpaRouter(CaseyMcGuireRoutes, MainAppRoutes, {
  sharedMiddleware: [spaRouteDecisionMiddleware],
});

export default function MainAppRouter() {
  return <RouterProvider router={router} />;
}
