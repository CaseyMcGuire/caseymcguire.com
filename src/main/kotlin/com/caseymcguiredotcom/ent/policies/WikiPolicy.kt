package com.caseymcguiredotcom.ent.policies

import com.caseymcguiredotcom.ent.Wiki
import com.caseymcguiredotcom.ent.WikiPolicyScope
import entkt.runtime.privacy.EntityPolicy
import entkt.runtime.privacy.allowAll
import org.springframework.stereotype.Component

@Component
class WikiPolicy : EntityPolicy<Wiki, WikiPolicyScope> {
  override fun configure(scope: WikiPolicyScope) = scope.run {
    privacy {
      load(allowAll)
    }
  }
}
