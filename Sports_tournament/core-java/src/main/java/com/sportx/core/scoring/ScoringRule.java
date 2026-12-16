package com.sportx.core.scoring;

import com.sportx.core.model.MatchResult;

/** Strategy contract for assigning competition points from a match result. */
public interface ScoringRule {
    String getSportCode();
    int getWinPoints();
    int getDrawPoints();
    int getLossPoints();
    int calculatePoints(MatchResult matchResult, boolean isWinner, boolean isDraw);
}
