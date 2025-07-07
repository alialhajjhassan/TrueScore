package org.example.truescore.data.model



/**
 * Represents a country involved in competitions.
 *
 * @property id Unique identifier for the country
 * @property name Country name
 * @property logo URL or path to the country's logo
 */
data class Country(
    val id: String = "",
    val name: String = "",
    val logo: String = ""
)