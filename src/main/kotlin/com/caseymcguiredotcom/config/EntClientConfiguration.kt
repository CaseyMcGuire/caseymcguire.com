package com.caseymcguiredotcom.config

import com.caseymcguiredotcom.ent.EntClient
import com.caseymcguiredotcom.ent.policies.AiChatMessagePolicy
import com.caseymcguiredotcom.ent.policies.AiChatPolicy
import com.caseymcguiredotcom.ent.policies.AssetChunkPolicy
import com.caseymcguiredotcom.ent.policies.AssetPolicy
import com.caseymcguiredotcom.ent.policies.DocumentMetadataPolicy
import com.caseymcguiredotcom.ent.policies.ExercisePolicy
import com.caseymcguiredotcom.ent.policies.PostPolicy
import com.caseymcguiredotcom.ent.policies.UserPolicy
import com.caseymcguiredotcom.ent.policies.WikiFolderPolicy
import com.caseymcguiredotcom.ent.policies.WikiPagePolicy
import com.caseymcguiredotcom.ent.policies.WikiPolicy
import com.caseymcguiredotcom.ent.policies.WorkoutPolicy
import com.caseymcguiredotcom.ent.policies.WorkoutSetPolicy
import entkt.postgres.PostgresDriver
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import javax.sql.DataSource

@Configuration
class EntClientConfiguration {

  @Bean
  fun entClient(
    dataSource: DataSource,
    aiChatMessagePolicy: AiChatMessagePolicy,
    aiChatPolicy: AiChatPolicy,
    assetChunkPolicy: AssetChunkPolicy,
    assetPolicy: AssetPolicy,
    documentMetadataPolicy: DocumentMetadataPolicy,
    exercisePolicy: ExercisePolicy,
    postPolicy: PostPolicy,
    userPolicy: UserPolicy,
    wikiFolderPolicy: WikiFolderPolicy,
    wikiPagePolicy: WikiPagePolicy,
    wikiPolicy: WikiPolicy,
    workoutPolicy: WorkoutPolicy,
    workoutSetPolicy: WorkoutSetPolicy,
  ): EntClient {
    return EntClient(PostgresDriver(dataSource)) {
      policies {
        aiChatMessages(aiChatMessagePolicy)
        aiChats(aiChatPolicy)
        assetChunks(assetChunkPolicy)
        assets(assetPolicy)
        documentMetadata(documentMetadataPolicy)
        exercises(exercisePolicy)
        posts(postPolicy)
        users(userPolicy)
        wikiFolders(wikiFolderPolicy)
        wikiPages(wikiPagePolicy)
        wikis(wikiPolicy)
        workouts(workoutPolicy)
        workoutSets(workoutSetPolicy)
      }
    }
  }
}
