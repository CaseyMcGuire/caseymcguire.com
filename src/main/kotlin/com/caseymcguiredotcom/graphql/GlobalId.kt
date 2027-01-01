package com.caseymcguiredotcom.graphql

/** The type name and the id that a global id carries. GlobalIdCodec parses one from its encoded form. */
data class GlobalId(val type: String, val id: String)
