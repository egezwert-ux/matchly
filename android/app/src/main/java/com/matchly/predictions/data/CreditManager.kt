package com.matchly.predictions.data

import com.matchly.predictions.data.model.CreditCosts
import com.matchly.predictions.data.model.Rewards
import com.matchly.predictions.data.model.SportType

object CreditManager {
    
    /**
     * Gets cost based on sport and section
     */
    fun getCost(sport: SportType, section: String): Int {
        return if (sport == SportType.FOOTBALL) {
            when (section.uppercase()) {
                "MAIN_PICK" -> CreditCosts.FB_MAIN_PICK
                "SCORE_PREDICTION" -> CreditCosts.FB_SCORE_PREDICTION
                "CORRECT_SCORE" -> CreditCosts.FB_CORRECT_SCORE
                "BTTS" -> CreditCosts.FB_BTTS
                "OVER_UNDER" -> CreditCosts.FB_OVER_UNDER
                "CARDS" -> CreditCosts.CARDS
                "CORNERS" -> CreditCosts.CORNERS
                "FULL_ANALYSIS" -> CreditCosts.FULL_ANALYSIS
                else -> 20
            }
        } else {
            // Basketball
            when (section.uppercase()) {
                "MAIN_PICK" -> CreditCosts.BB_MAIN_PICK
                "SPREAD" -> CreditCosts.BB_SPREAD
                "TOTAL_POINTS" -> CreditCosts.BB_TOTAL_POINTS
                "QUARTER_WINNER" -> CreditCosts.BB_QUARTER_WINNER
                "FULL_ANALYSIS" -> CreditCosts.FULL_ANALYSIS
                else -> 25
            }
        }
    }

    // Rewards
    const val REWARD_GUESS_CORRECT = Rewards.CORRECT_GUESS
    const val REWARD_DAILY_CLAIM = Rewards.DAILY_REWARD
    
    // Limits
    const val DAILY_GUESS_LIMIT = Rewards.DAILY_GUESS_LIMIT
}
