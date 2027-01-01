package com.caseymcguiredotcom.graphql

import com.netflix.graphql.dgs.DgsScalar
import graphql.GraphQLContext
import graphql.execution.CoercedVariables
import graphql.language.Value
import graphql.scalars.ExtendedScalars
import graphql.schema.Coercing
import tools.jackson.databind.JsonNode
import tools.jackson.databind.ObjectMapper
import java.util.Locale

/**
 * The JSON scalar of the GraphQL schema. Fetchers give and receive a JsonNode; the reading and
 * writing of the value itself is left to the extended scalars library.
 */
@DgsScalar(name = "JSON")
class JsonScalar(
  private val objectMapper: ObjectMapper,
) : Coercing<JsonNode, Any> {
  companion object {
    private val JSON_COERCING = ExtendedScalars.Json.coercing
  }

  override fun serialize(dataFetcherResult: Any, graphQLContext: GraphQLContext, locale: Locale): Any? {
    val plainValue = objectMapper.convertValue(dataFetcherResult, Any::class.java)

    return JSON_COERCING.serialize(plainValue, graphQLContext, locale)
  }

  override fun parseValue(input: Any, graphQLContext: GraphQLContext, locale: Locale): JsonNode {
    val plainValue = JSON_COERCING.parseValue(input, graphQLContext, locale)

    return objectMapper.valueToTree(plainValue)
  }

  override fun parseLiteral(
    input: Value<*>,
    variables: CoercedVariables,
    graphQLContext: GraphQLContext,
    locale: Locale,
  ): JsonNode {
    val plainValue = JSON_COERCING.parseLiteral(input, variables, graphQLContext, locale)

    return objectMapper.valueToTree(plainValue)
  }
}
