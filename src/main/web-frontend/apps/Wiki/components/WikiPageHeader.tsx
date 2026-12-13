import * as stylex from "@stylexjs/stylex";
import {SpaLink} from "@spa-kit/react-router";
import {WikiBreakpoints, WikiStyles} from "apps/Wiki/components/WikiStyles.stylex";
import {Menu} from "lucide-react";
import {WikiRoutes} from "__generated__/routes/WikiRoutes";

const styles = stylex.create({
  header: {
    width: '100%',
    height: WikiStyles.headerHeight,
    borderBottomStyle: "solid",
    backgroundColor: "rgb(255, 255, 255)",
    borderBottomWidth: 1,
    borderBottomColor: "rgb(229, 231, 235)",
    position: 'fixed',
    display: 'flex',
    alignItems: 'center',
    justifyContent: 'space-between'
  },
  menuContainer: {
    marginRight: 8,
    display: {
      default: 'none',
      [WikiBreakpoints.mobile]: 'block'
    }
  },
  menuButton: {
    borderStyle: 'none',
    backgroundColor: 'transparent',
    color: 'rgb(0, 0, 0)',
    padding: 6,
    borderRadius: 6,
    display: 'flex',
    alignItems: 'center',
    ':hover': {
      backgroundColor: 'rgba(0,0,0,0.05)',
      cursor: 'pointer',
    },
  },
  headerText: {
    fontSize: 24,
    paddingLeft: 12,
    fontWeight: 'bold'
  },
  headerLink: {
    textDecoration: 'none',
    color: 'inherit',
  },
});

type Props = {
  onMenuButtonClick?: () => void
}

export default function WikiPageHeader(props: Props) {
  return (
    <div sx={styles.header}>
      <SpaLink {...stylex.props(styles.headerLink)} to={WikiRoutes.WikiHome()}>
        <span sx={styles.headerText}>WikiMate</span>
      </SpaLink>
      {props.onMenuButtonClick && (
        <div sx={styles.menuContainer}>
          <button
            type="button"
            aria-label="Open wiki sidebar"
            sx={styles.menuButton}
            onClick={props.onMenuButtonClick}
          >
            <Menu size={28}/>
          </button>
        </div>
      )}
    </div>
  );
}
