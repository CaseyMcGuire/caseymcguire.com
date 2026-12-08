package models

import com.caseymcguiredotcom.ent.User
import com.caseymcguiredotcom.ent.schema.Role
import org.springframework.security.core.GrantedAuthority
import org.springframework.security.core.authority.SimpleGrantedAuthority
import org.springframework.security.core.userdetails.UserDetails

data class UserDetailsImpl(
  val userId: Int,
  private val email: String,
  private val passwordHash: String,
  private val roleAtSignIn: Role?,
) : UserDetails {

  companion object {
    fun fromUser(user: User): UserDetailsImpl {
      return UserDetailsImpl(
        userId = user.id,
        email = user.email,
        passwordHash = user.password,
        roleAtSignIn = user.role,
      )
    }
  }

  override fun getAuthorities(): MutableCollection<out GrantedAuthority> {
    if (roleAtSignIn == null) {
      return mutableListOf()
    }
    return mutableListOf(SimpleGrantedAuthority("ROLE_${roleAtSignIn.name}"))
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
