package com.sportx.core.scoring;

import com.sportx.core.model.MatchResult;

/** Cricket league points: two for a win and one for a draw. */
public class CricketScoringRule implements ScoringRule {
    @Override public String getSportCode() { return "CR-11"; }
    @Override public int getWinPoints() { return 2; }
    @Override public int getDrawPoints() { return 1; }
    @Override public int getLossPoints() { return 0; }

    @Override
    public int calculatePoints(MatchResult matchResult, boolean isWinner, boolean isDraw) {
        if (isDraw) return getDrawPoints();
        return isWinner ? getWinPoints() : getLossPoints();
    }
}
