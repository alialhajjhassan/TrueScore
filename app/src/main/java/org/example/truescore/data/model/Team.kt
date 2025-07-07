package org.example.truescore.data.model




/**
 * Represents a sports team.
 *
 * @property id Unique team ID
 * @property teamName Full name of the team
 * @property abbreviatedName Abbreviated name used in UI
 * @property teamIcon URL or path to the team's logo/icon
 */
data class Team(
    val id: String = "",
    val teamName: String = "",
    val abbreviatedName: String = "",
    val teamIcon: String = ""
)