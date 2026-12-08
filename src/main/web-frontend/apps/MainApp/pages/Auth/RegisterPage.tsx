import * as React from "react";
import {commit} from "apps/MainApp/mutations/RegisterMutation";
import FormField from "apps/MainApp/pages/Auth/components/FormField";
import {useState} from "react";
import { useNavigate } from "react-router";
import Page from "apps/MainApp/components/Page";
import AuthFormContainer from "apps/MainApp/pages/Auth/components/AuthFormContainer";
import * as stylex from "@stylexjs/stylex";
import {CaseyMcGuireRoutes} from "__generated__/routes/CaseyMcGuireRoutes";

const styles = stylex.create({
  submitButton: {
    backgroundColor: 'rgb(37, 99, 235)',
    padding: '8px 16px',
    borderRadius: '4px',
    borderStyle: 'none',
    color: 'white',
    cursor: 'pointer',
    fontSize: '16px',
    width: '100%'
  },
  loginHeader: {
    fontSize: '24px',
    fontWeight: '700',
    marginBottom: '16px'
  },
  errorAlert: {
    backgroundColor: 'rgb(254, 226, 226)',
    padding: '16px',
    color: 'rgb(153, 25, 25)',
    borderRadius: '6px',
    marginBottom: '16px'
  },
})

export default function RegisterPage() {
  const [password, setPassword] = useState('');
  const [email, setEmail] = useState('');
  const [wasRegistrationRefused, setWasRegistrationRefused] = useState(false);
  const navigate = useNavigate();
  return (
    <Page>
      <AuthFormContainer>
        <div sx={styles.loginHeader}>
          {'Create Account'}
        </div>
        {
          wasRegistrationRefused && (
            <div sx={styles.errorAlert}>
              {'No account was created. Only an admin can create one while signed in.'}
            </div>
          )
        }
    <div>
      <FormField formName={"Email"} placeholder={"Enter your email"} type={"text"} onChange={(text) => {
        setEmail(text);
      }}/>
      <FormField formName={"Password"} placeholder={"Enter your password"} type={"password"} onChange={(text) => {
        setPassword(text);
      }}/>
      <button sx={styles.submitButton} onClick={() => {
        commit(email, password, (success) => {
          if (success) {
            navigate(`${CaseyMcGuireRoutes.Login().href}?success=true`)
          } else {
            setWasRegistrationRefused(true);
          }
        })
      }
      }>
        Submit
      </button>
    </div>
      </AuthFormContainer>
    </Page>)
}
