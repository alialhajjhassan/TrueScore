package org.example.truescore.ui.profile.model

import org.example.truescore.data.model.BetOption


/**
 * Rappresenta la previsione di una singola partita.
 *
 * @property homeTeam Nome della squadra di casa.
 * @property awayTeam Nome della squadra ospite.
 * @property leagueId Identificativo della lega a cui appartiene la partita.
 * @property leagueName Nome della lega.
 * @property match Informazioni dettagliate della partita (score, stato, risultato).
 * @property selected Opzione di scommessa selezionata (1, X, 2).
 * @property time Orario della partita (formato HH:mm).
 * @property logoHome URL o risorsa dell'icona/logo della squadra di casa.
 * @property logoAway URL o risorsa dell'icona/logo della squadra ospite.
 */

data class MatchPrediction(
    val homeTeam: String = "",
    val awayTeam: String = "",
    val leagueId: String = "",
    val leagueName: String = "",
    val match: MatchPredictionInfo,
    val selected: BetOption,
    val result: String = "",
    val time: String = "",
    val logoHome: String = "",
    val logoAway: String = ""
)

/**
 * Contains detailed information about a match.
 *
 * @property matchId Unique identifier of the match.
 * @property scoreHome Home team score (string).
 * @property scoreAway Away team score (string).
 * @property status Current status of the match (e.g., "FT" for finished).
 * @property result Predicted final result ("ONE", "TWO", "X", or empty).
 */
data class MatchPredictionInfo(
    val matchId: String = "",
    val scoreHome: String = "",
    val scoreAway: String = "",
    val status: String = "",
    val result: String = "",
)