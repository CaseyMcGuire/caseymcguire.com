import type {SpaRouterConfig} from "@spa-kit/react-router";
import * as React from "react";
import MovieHomePage from "./MovieHomePage";
import MovieAppTvPage from "./MovieAppTvPage";
import {MoviesRoutes} from "__generated__/routes/MoviesRoutes";

const movieAppRoutes = {
  MoviesIndex: { render: () => <MovieHomePage /> },
  TelevisionIndex: { render: () => <MovieAppTvPage /> },
} satisfies SpaRouterConfig<typeof MoviesRoutes>;

export default movieAppRoutes;
