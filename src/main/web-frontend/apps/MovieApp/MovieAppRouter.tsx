import * as React from "react";
import {graphql} from "react-relay";
import {useLazyLoadQuery} from "react-relay/hooks";
import {MovieAppRouterQuery} from "__generated__/relay/MovieAppRouterQuery.graphql";
import {RouterProvider} from "react-router";
import movieAppRoutes from "./MovieAppRoutes";
import {createSpaRouter} from "@spa-kit/react-router";
import {MoviesRoutes} from "__generated__/routes/MoviesRoutes";
import {spaRouteDecisionMiddleware} from "utils/SpaRouting";

const router = createSpaRouter(MoviesRoutes, movieAppRoutes, {
  sharedMiddleware: [spaRouteDecisionMiddleware],
});

export default function MovieAppRouter() {
  const query = graphql`
    query MovieAppRouterQuery {
      movieApi {
        movie(id: "464052") {
          title
        }        
      }
    }
  `;

  const response = useLazyLoadQuery<MovieAppRouterQuery>(query, {})
  return <RouterProvider router={router} />;
}
