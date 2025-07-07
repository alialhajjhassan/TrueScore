package org.example.truescore.data.model



/**
 * Represents a sports league.
 *
 * @property id Unique league ID
 * @property name League name
 * @property logo URL or path to the league logo
 * @property countryId ID of the country to which this league belongs
 */
data class League(
    val id: String = "",
    val name: String = "",
    val logo: String = "",
    val countryId: String = ""
)