package models

import com.caseymcguiredotcom.ent.User
import org.springframework.security.core.GrantedAuthority
import org.springframework.security.core.userdetails.UserDetails

data class UserDetailsImpl(
  val userId: Int,
  private val email: String,
  private val passwordHash: String,
) : UserDetails {

  companion object {
    fun fromUser(user: User): UserDetailsImpl {
      return UserDetailsImpl(
        userId = user.id,
        email = user.email,
        passwordHash = user.password,
      )
    }
  }

  override fun getAuthorities(): MutableCollection<out GrantedAuthority> {
    return mutableListOf()
  }

  override fun isEnabled(): Boolean {
    return true
  }

  override fun getUsername(): String {
    return email
  }

  override fun isCredentialsNonExpired(): Boolean {
    return true
  }

  override fun getPassword(): String {
    return passwordHash
  }

  override fun isAccountNonExpired(): Boolean {
    return true
  }

  override fun isAccountNonLocked(): Boolean {
    return true
  }
}
