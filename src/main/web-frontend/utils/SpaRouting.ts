import {createSpaRouteDecisionMiddleware} from "@spa-kit/react-router";
import {CaseyMcGuireRoutes} from "__generated__/routes/CaseyMcGuireRoutes";

export const spaRouteDecisionMiddleware = createSpaRouteDecisionMiddleware({
  onError: {
    type: "denied",
    destination: CaseyMcGuireRoutes.InternalServerError().href,
  },
});
