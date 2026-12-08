import type {SpaRouterConfig} from "@spa-kit/react-router";
import HomePage from "apps/MainApp/pages/Home/HomePage";
import * as React from "react";
import ResumePage from "apps/MainApp/pages/Resume/Resume";
import IndexPostPage from "apps/MainApp/pages/Posts/IndexPostPage";
import CreatePostPage from "apps/MainApp/pages/Posts/CreatePostPage";
import SinglePostPage from "apps/MainApp/pages/Posts/ShowPostPage";
import LoginPage from "apps/MainApp/pages/Auth/LoginPage";
import RegisterPage from "apps/MainApp/pages/Auth/RegisterPage";
import EditPostPage from "apps/MainApp/pages/Posts/EditPostPage";
import Page from "apps/MainApp/components/Page";
import TetrisPage from "apps/MainApp/pages/Tetris/TetrisPage";
import ProjectsPage from "apps/MainApp/pages/Projects/ProjectsPage";
import NftPreview from "apps/MainApp/pages/Random/NftPreview/NftPreview";
import {CaseyMcGuireRoutes} from "__generated__/routes/CaseyMcGuireRoutes";

const MainAppRoutes = {
  BlogIndex: { render: () => <HomePage /> },
  Resume: { render: () => <ResumePage /> },
  PostsIndex: { render: context => <IndexPostPage {...context} /> },
  ViewPostsPage: { render: context => <IndexPostPage {...context} /> },
  NewPost: { render: () => <CreatePostPage /> },
  ViewPost: { render: context => <SinglePostPage {...context} /> },
  EditPost: { render: context => <EditPostPage {...context} /> },
  Login: { render: context => <LoginPage {...context} /> },
  Register: { render: () => <RegisterPage /> },
  Tetris: { render: () => <TetrisPage /> },
  NotFound: { render: () => <Page><div>404</div></Page> },
  InternalServerError: { render: () => <Page><div>500: Internal Server Error</div></Page> },
  Projects: { render: () => <ProjectsPage /> },
  NftPreview: { render: () => <NftPreview /> },
} satisfies SpaRouterConfig<typeof CaseyMcGuireRoutes>;

export default MainAppRoutes;
