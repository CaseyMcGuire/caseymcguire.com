package com.caseymcguiredotcom.config

import com.caseymcguiredotcom.ent.EntClient
import com.caseymcguiredotcom.ent.policies.PostPolicy
import com.caseymcguiredotcom.ent.policies.UserPolicy
import com.caseymcguiredotcom.ent.policies.WikiFolderPolicy
import entkt.postgres.PostgresDriver
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import javax.sql.DataSource

@Configuration
class EntClientConfiguration {

  @Bean
  fun entClient(
    dataSource: DataSource,
    postPolicy: PostPolicy,
    userPolicy: UserPolicy,
    wikiFolderPolicy: WikiFolderPolicy,
  ): EntClient {
    return EntClient(PostgresDriver(dataSource)) {
      policies {
        posts(postPolicy)
        users(userPolicy)
        wikiFolders(wikiFolderPolicy)
      }
    }
  }
}
