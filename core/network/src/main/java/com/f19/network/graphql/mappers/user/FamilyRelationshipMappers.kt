package com.f19.network.graphql.mappers.user

import com.f19.network.user.graphql.GetFamilyRelationshipsQuery

/**
 * Mappers for family relationships GraphQL operations
 *
 * Note: Since there's no specific family relationships response in the domain model,
 * these mappers provide access to the raw GraphQL data. Consumers should handle
 * the FamilyRelationship type directly or create domain entities as needed.
 */

/**
 * Extension to get list of family relationships from query
 */
fun GetFamilyRelationshipsQuery.Data.getFamilyRelationships() = this.familyRelationships
