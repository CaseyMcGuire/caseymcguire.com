package com.caseymcguiredotcom.config

import com.caseymcguiredotcom.auth.AppViewer
import com.caseymcguiredotcom.ent.EntClient
import com.caseymcguiredotcom.ent.GeneratedEntExplorerRegistry
import com.caseymcguiredotcom.services.SessionService
import entkt.explorer.EntExplorer
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration
class EntExplorerConfiguration {

  @Bean
  fun entExplorer(
    entClient: EntClient,
    sessionService: SessionService,
  ): EntExplorer<AppViewer, EntClient> {
    return EntExplorer(entClient, GeneratedEntExplorerRegistry) {
      path = "/_ent"
      authorize { sessionService.isLoggedInUserAdmin() }
      viewerContext { sessionService.getViewerContext() }
    }
  }
}
