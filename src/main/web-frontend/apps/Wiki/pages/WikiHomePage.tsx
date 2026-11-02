import {useSpaNavigate} from "@spa-kit/react-router";
import WikiPageWrapper from "apps/Wiki/components/WikiPageWrapper";
import * as stylex from "@stylexjs/stylex";
import {graphql} from "react-relay";
import WikisTable from "apps/Wiki/components/WikisTable";
import {useLazyLoadQuery} from "react-relay/hooks";
import {WikiHomePageQuery} from "__generated__/relay/WikiHomePageQuery.graphql";
import Button from "components/buttons/Button";

import AdminComponentGating from "components/gating/AdminComponentGating";
import {WikiRoutes} from "__generated__/routes/WikiRoutes";

const styles = stylex.create({
  container: {
    display: 'flex',
    flexDirection: 'column',
    alignItems: 'center',
    height: '100%',
    marginTop: 64,
  },
  buttonContainer: {
    display: 'flex',
    flexDirection: 'row',
    justifyContent: 'flex-end',
    marginBottom: 12
  }
});

export default function WikiHomePage() {
  const data = useLazyLoadQuery<WikiHomePageQuery>(
    graphql`
      query WikiHomePageQuery {
        ...WikisTable_wikis
      }
    `,
    {}
  );

  const navigate = useSpaNavigate();

  return (
    <WikiPageWrapper wikiName={"Home"}>
      <div sx={styles.container}>
        <div>
          <AdminComponentGating>
            <div sx={styles.buttonContainer}>
              <Button text={"Create Wiki"} onClick={() => {
                navigate(WikiRoutes.NewWikiPage())
              }}/>
            </div>
          </AdminComponentGating>
          <WikisTable wikis={data}/>
        </div>
      </div>
    </WikiPageWrapper>
  )
}
