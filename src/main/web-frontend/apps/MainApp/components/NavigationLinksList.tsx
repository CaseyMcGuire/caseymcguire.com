import * as React from "react";
import {SpaLink} from "@spa-kit/react-router";
import {postWithCsrfAndRedirect} from "components/csrf/CsrfUtils";
import LoggedInComponentGating from "components/gating/LoggedInComponentGating";
import * as stylex from "@stylexjs/stylex";
import type {RouteTarget} from "__generated__/routes/CaseyMcGuireRoutes";
import {CaseyMcGuireRoutes} from "__generated__/routes/CaseyMcGuireRoutes";
import {WikiRoutes} from "__generated__/routes/WikiRoutes";

const styles = stylex.create({
  navigationBarContainer: {
    display: 'flex',
    flexDirection: 'column',
    justifyContent: 'center',
  },
  navigationList: {
    listStyleType: 'none',
    display: 'flex',
    flexDirection: 'row'
  },
  navigationListMobile: {
    listStyleType: 'none',
    display: 'flex',
    flexDirection: 'column',
    fontSize: '25px'
  },
  navBarItem: {
    marginRight: '8px'
  },
  navBarItemMobile: {
    margin: '5px 15px'
  },
  navBarLinkMobile: {
    textDecorationLine: 'none',
    display: 'flex'
  },
  navBarLink: {
    color: 'inherit',
    textDecorationLine: 'underline'
  },
  logoutButton: {
    backgroundColor: 'white',
    borderWidth: 0,
    borderStyle: 'none',
    font: 'inherit',
    cursor: 'pointer'
  },
  logoutButtonUnderline: {
    textDecorationLine: 'underline'
  },
  menuButtonContainer: {
    display: 'none'
  },
});

export default function NavigationLinksList(props: { isMobile: boolean }) {
  return (
    <ul
      sx={props.isMobile ? styles.navigationListMobile : styles.navigationList}
    >
      <NavigationLink name="Home" link={CaseyMcGuireRoutes.BlogIndex()} isMobile={props.isMobile} />
      <NavigationLink name="Resume" link={CaseyMcGuireRoutes.Resume()} isMobile={props.isMobile} />
      <NavigationLink name="Blog" link={CaseyMcGuireRoutes.PostsIndex()} isMobile={props.isMobile} />
      <NavigationLink
        name="Projects"
        link={CaseyMcGuireRoutes.Projects()}
        isMobile={props.isMobile}
      />
      <NavigationLink
        name="Wiki"
        link={WikiRoutes.WikiHome().href}
        isMobile={props.isMobile}
        useHardLink={true}
      />
      <LoggedInComponentGating>
        <NavigationLogoutLink isMobile={props.isMobile} />
      </LoggedInComponentGating>
    </ul>
  );
}

function NavigationLogoutLink(props: { isMobile: boolean }) {
  return (
    <li
      sx={props.isMobile ? styles.navBarItemMobile : styles.navBarItem}
    >
      <form
        onSubmit={async (e) => {
          e.preventDefault();
          try {
            await postWithCsrfAndRedirect('/logout');
          } catch (err) {
            console.error('Logout request failed:', err);
            window.location.href = CaseyMcGuireRoutes.BlogIndex().href;
          }
        }}
      >
        <input
          sx={[
            styles.logoutButton,
            !props.isMobile && styles.logoutButtonUnderline,
          ]}
          type="submit"
          value="Logout"
        />
      </form>
    </li>
  );
}

type NavigationLinkProps = {
  name: string;
  isMobile: boolean;
} & (
  | { useHardLink: true; link: string }
  | { useHardLink?: false; link: RouteTarget }
);

function NavigationLink(props: NavigationLinkProps) {
  const linkStyles = props.isMobile
    ? styles.navBarLinkMobile
    : styles.navBarLink;

  const itemStyles = props.isMobile
    ? styles.navBarItemMobile
    : styles.navBarItem;

  return (
    <li sx={itemStyles}>
      {props.useHardLink ? (
        <a sx={linkStyles} href={props.link}>
          {props.name}
        </a>
      ) : (
        <SpaLink {...stylex.props(linkStyles)} to={props.link}>
          {props.name}
        </SpaLink>
      )}
    </li>
  );
}
