package com.caseymcguiredotcom.config

import com.caseymcguiredotcom.auth.RememberMeTokenRepository
import com.caseymcguiredotcom.auth.AiAgentTokenFilter
import com.caseymcguiredotcom.auth.SignInFailureHandler
import com.caseymcguiredotcom.auth.SignInSuccessHandler
import com.caseymcguiredotcom.services.UserDetailsServiceImpl
import org.springframework.beans.factory.annotation.Value
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.core.annotation.Order
import org.springframework.http.HttpStatus
import org.springframework.security.authentication.AuthenticationManager
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder
import org.springframework.security.config.annotation.web.builders.HttpSecurity
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity
import org.springframework.security.config.annotation.web.invoke
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.security.config.http.SessionCreationPolicy
import org.springframework.security.web.SecurityFilterChain
import org.springframework.security.web.authentication.AnonymousAuthenticationFilter
import org.springframework.security.web.authentication.HttpStatusEntryPoint


@EnableWebSecurity
@Configuration
open class SecurityConfiguration(
  private val userDetailsService: UserDetailsServiceImpl,
  private val signInSuccessHandler: SignInSuccessHandler,
  private val signInFailureHandler: SignInFailureHandler,
  private val rememberMeTokenRepository: RememberMeTokenRepository,
  @Value("\${mcp.token:}") private val mcpToken: String,
) {
  @Bean
  fun passwordEncoder(): PasswordEncoder {
    return BCryptPasswordEncoder()
  }

  @Bean
  open fun authenticationManager(http: HttpSecurity): AuthenticationManager {
    val authenticationManagerBuilder = http.getSharedObject(
      AuthenticationManagerBuilder::class.java
    )
    authenticationManagerBuilder.userDetailsService(userDetailsService)
      .passwordEncoder(passwordEncoder())
    return authenticationManagerBuilder.build()
  }

  @Bean
  @Order(1)
  open fun mcpFilterChain(http: HttpSecurity): SecurityFilterChain {
    http {
      securityMatcher("/mcp")
      csrf { disable() }
      sessionManagement { sessionCreationPolicy = SessionCreationPolicy.STATELESS }
      addFilterBefore<AnonymousAuthenticationFilter>(AiAgentTokenFilter(mcpToken))
      authorizeHttpRequests {
        authorize(anyRequest, authenticated)
      }
      exceptionHandling {
        authenticationEntryPoint = HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED)
      }
    }

    return http.build()
  }

  @Bean
  @Order(2)
  open fun filterChain(http: HttpSecurity): SecurityFilterChain {

    http {
      authorizeHttpRequests {
        authorize("/**", permitAll)
      }
      formLogin {
        loginPage = "/login"
        authenticationSuccessHandler = signInSuccessHandler
        authenticationFailureHandler = signInFailureHandler
        // note usernameParameter and password parameter aren't available yet but they will be at some point:
        // https://github.com/spring-projects/spring-security/issues/14474
      }
      rememberMe {
        tokenRepository = rememberMeTokenRepository
        userDetailsService = this@SecurityConfiguration.userDetailsService
        alwaysRemember = true
        tokenValiditySeconds = RememberMeTokenRepository.TOKEN_LIFETIME.toSeconds().toInt()
      }
      logout {
        logoutSuccessUrl = "/"
      }
    }
    // Drop into the Java DSL because the Kotlin `csrf { ... }` block doesn't expose `spa()` yet.
    // `spa()` wires up the SPA-friendly setup: CookieCsrfTokenRepository.withHttpOnlyFalse(),
    // a hybrid request handler (XOR for rendered tokens to mitigate BREACH, plain for header
    // lookups so the JS frontend can echo the cookie back), and eager token loading so the
    // XSRF-TOKEN cookie is actually emitted on read-only requests.
    http.csrf { it.spa() }

    return http.build();
  }
}
