package com.sportx.core;

import com.sportx.core.model.DrawResult;
import com.sportx.core.model.MatchResult;
import com.sportx.core.model.WinResult;
import com.sportx.core.domain.Team;
import com.sportx.core.scoring.BasketballScoringRule;
import com.sportx.core.scoring.CricketScoringRule;
import com.sportx.core.scoring.FootballScoringRule;
import com.sportx.core.scoring.ScoringRule;
import com.sportx.core.scoring.ScoringRuleFactory;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("SportX scoring strategy business rules")
class ScoringRuleStrategyTest {

    @ParameterizedTest(name = "{0}: win={1}, draw={2}, loss={3}")
    @CsvSource({
            "FB-11, 3, 1, 0",
            "CR-11, 2, 1, 0",
            "BB-5, 2, 0, 0"
    })
    @DisplayName("exposes the correct points for each sport")
    void exposesSportPoints(String code, int win, int draw, int loss) {
        ScoringRule rule = ScoringRuleFactory.getRule(code);

        assertAll(
                () -> assertEquals(code, rule.getSportCode()),
                () -> assertEquals(win, rule.getWinPoints()),
                () -> assertEquals(draw, rule.getDrawPoints()),
                () -> assertEquals(loss, rule.getLossPoints())
        );
    }

    @Test
    @DisplayName("football awards three for a win and one for a draw")
    void footballCalculatesWinAndDraw() {
        ScoringRule rule = new FootballScoringRule();
        MatchResult result = sampleResult();

        assertEquals(3, rule.calculatePoints(result, true, false));
        assertEquals(1, rule.calculatePoints(result, false, true));
        assertEquals(0, rule.calculatePoints(result, false, false));
    }

    @Test
    @DisplayName("cricket awards one point for a draw")
    void cricketCalculatesDraw() {
        ScoringRule rule = new CricketScoringRule();
        assertEquals(1, rule.calculatePoints(sampleResult(), false, true));
    }

    @Test
    @DisplayName("basketball awards no points for a draw or a loss")
    void basketballRejectsDrawPointsByRule() {
        ScoringRule rule = new BasketballScoringRule();
        assertEquals(0, rule.calculatePoints(sampleResult(), false, true));
        assertEquals(0, rule.calculatePoints(sampleResult(), false, false));
    }

    @Test
    @DisplayName("factory defaults unknown and null codes to football")
    void factoryUsesSafeFootballFallback() {
        assertEquals("FB-11", ScoringRuleFactory.getRule("unknown").getSportCode());
        assertEquals("FB-11", ScoringRuleFactory.getRule(null).getSportCode());
    }

    private MatchResult sampleResult() {
        Team home = new Team(1L, 1L, "Home", "H", "College", 10L);
        Team away = new Team(2L, 1L, "Away", "A", "College", 11L);
        return new WinResult(home, away, 2, 1, "sample");
    }
}
