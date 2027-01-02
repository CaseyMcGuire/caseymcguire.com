package com.caseymcguiredotcom.auth

import com.caseymcguiredotcom.AbstractIntegrationTest
import com.caseymcguiredotcom.TestUsers
import com.caseymcguiredotcom.ent.User
import jakarta.servlet.Filter
import jakarta.servlet.http.Cookie
import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatThrownBy
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.beans.factory.annotation.Qualifier
import org.springframework.mock.web.MockHttpSession
import org.springframework.security.core.context.SecurityContext
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.security.web.context.HttpSessionSecurityContextRepository
import org.springframework.test.web.servlet.MvcResult
import org.springframework.test.web.servlet.get
import org.springframework.test.web.servlet.post
import org.springframework.test.web.servlet.setup.DefaultMockMvcBuilder
import org.springframework.test.web.servlet.setup.MockMvcBuilders
import org.springframework.web.context.WebApplicationContext
import java.net.URLDecoder
import java.util.Base64
import java.util.Date
import java.util.UUID

class RememberMeIntegrationTest @Autowired constructor(
  webApplicationContext: WebApplicationContext,
  @Qualifier("springSecurityFilterChain") springSecurityFilterChain: Filter,
  private val passwordEncoder: PasswordEncoder,
  private val rememberMeTokenRepository: RememberMeTokenRepository,
  private val testUsers: TestUsers,
) : AbstractIntegrationTest() {

  companion object {
    private const val PASSWORD = "correct horse battery staple"
    private const val REMEMBER_ME_COOKIE = "remember-me"
    private const val CSRF_TOKEN = "test-csrf-token"
  }

  private val mvc = MockMvcBuilders.webAppContextSetup(webApplicationContext)
    .addFilters<DefaultMockMvcBuilder>(springSecurityFilterChain)
    .build()

  @Test
  fun `signing in gives the browser a cookie that lasts a year, without asking to be remembered`() {
    val user = createUserWithPassword()

    val rememberMeCookie = signIn(user).response.getCookie(REMEMBER_ME_COOKIE)!!

    assertThat(rememberMeCookie.maxAge).isEqualTo(365 * 24 * 60 * 60)
    assertThat(rememberMeCookie.isHttpOnly).isTrue()
    assertThat(rememberMeTokenRepository.getTokenForSeries(readSeries(rememberMeCookie))!!.username).isEqualTo(user.email)
  }

  @Test
  fun `the cookie signs the user in again when their session is gone`() {
    val user = createUserWithPassword()
    val rememberMeCookie = signIn(user).response.getCookie(REMEMBER_ME_COOKIE)!!

    val result = visitHomeWith(rememberMeCookie, session = MockHttpSession())

    assertThat(findSignedInEmail(result)).isEqualTo(user.email)
  }

  @Test
  fun `a visitor with no cookie is not signed in`() {
    val result = mvc.get("/") { session = MockHttpSession() }.andReturn()

    assertThat(findSignedInEmail(result)).isNull()
  }

  @Test
  fun `logging out ends the remembered sign-in, so a copy of the cookie no longer works`() {
    val user = createUserWithPassword()
    val signedIn = signIn(user)
    val rememberMeCookie = signedIn.response.getCookie(REMEMBER_ME_COOKIE)!!

    mvc.post("/logout") {
      session = signedIn.request.session as MockHttpSession
      cookie(rememberMeCookie, Cookie("XSRF-TOKEN", CSRF_TOKEN))
      header("X-XSRF-TOKEN", CSRF_TOKEN)
    }

    assertThat(rememberMeTokenRepository.getTokenForSeries(readSeries(rememberMeCookie))).isNull()
    assertThat(findSignedInEmail(visitHomeWith(rememberMeCookie, session = MockHttpSession()))).isNull()
  }

  @Test
  fun `replacing a token that no longer exists fails, so the sign-in it belongs to is refused`() {
    assertThatThrownBy { rememberMeTokenRepository.updateToken(UUID.randomUUID().toString(), "new-value", Date()) }
      .isInstanceOf(IllegalStateException::class.java)
  }

  private fun createUserWithPassword(): User {
    return testUsers.createUser(role = null, hashedPassword = passwordEncoder.encode(PASSWORD)!!)
  }

  private fun signIn(user: User): MvcResult {
    return mvc
      .post("/login") {
        param("username", user.email)
        param("password", PASSWORD)
        cookie(Cookie("XSRF-TOKEN", CSRF_TOKEN))
        header("X-XSRF-TOKEN", CSRF_TOKEN)
      }
      .andReturn()
  }

  private fun visitHomeWith(rememberMeCookie: Cookie, session: MockHttpSession): MvcResult {
    return mvc
      .get("/") {
        this.session = session
        cookie(rememberMeCookie)
      }
      .andReturn()
  }

  private fun findSignedInEmail(result: MvcResult): String? {
    val securityContext = result.request.session
      ?.getAttribute(HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY) as SecurityContext?

    return securityContext?.authentication?.name
  }

  /**
   * A remember-me cookie holds its series and its token value, joined by a colon and encoded as Base64.
   */
  private fun readSeries(rememberMeCookie: Cookie): String {
    val padded = rememberMeCookie.value.padEnd((rememberMeCookie.value.length + 3) / 4 * 4, '=')

    return String(Base64.getDecoder().decode(padded))
      .split(":")
      .first()
      .let { URLDecoder.decode(it, Charsets.UTF_8) }
  }
}
