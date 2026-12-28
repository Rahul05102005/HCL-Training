package com.hcl.day40;

public class FeeCalculator {
    public static final int MAX_PARTICIPANTS = 100;
    private static final int BASE_FEE = 500;
    private static final int FEE_PER_PARTICIPANT = 100;

    public int calculateFee(int participants, boolean earlyBird) {
        if (participants < 0) {
            throw new IllegalArgumentException("Participant count cannot be negative");
        }
        if (participants > MAX_PARTICIPANTS) {
            throw new IllegalArgumentException("Participant count cannot exceed " + MAX_PARTICIPANTS);
        }
        if (participants == 0) {
            return 0;
        }

        int total = BASE_FEE + participants * FEE_PER_PARTICIPANT;
        return earlyBird ? total * 90 / 100 : total;
    }

    public int calculateFee(int participants) {
        return calculateFee(participants, false);
    }
}
