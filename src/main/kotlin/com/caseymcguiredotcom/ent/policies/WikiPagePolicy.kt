package com.caseymcguiredotcom.ent.policies

import com.caseymcguiredotcom.ent.WikiPage
import com.caseymcguiredotcom.ent.WikiPagePolicyScope
import entkt.runtime.privacy.EntityPolicy
import entkt.runtime.privacy.allowAll
import org.springframework.stereotype.Component

@Component
class WikiPagePolicy : EntityPolicy<WikiPage, WikiPagePolicyScope> {
  override fun configure(scope: WikiPagePolicyScope) = scope.run {
    privacy {
      load(allowAll)
    }
  }
}
