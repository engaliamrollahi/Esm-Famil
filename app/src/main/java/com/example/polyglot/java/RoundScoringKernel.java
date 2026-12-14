package com.example.polyglot.java;

/**
 * High-speed Java 11 primitive scoring kernel for 10/5/0 round evaluation,
 * multiplayer ranking, and economy coin calculations.
 */
public final class RoundScoringKernel {

    public static final int SCORE_UNIQUE = 10;
    public static final int SCORE_SHARED = 5;
    public static final int SCORE_EMPTY_OR_INVALID = 0;

    private RoundScoringKernel() {
        // Utility class
    }

    /**
     * Returns packed pair: high 16 bits = localScore, low 16 bits = opponentScore.
     * Uses native C/C++ JNI implementation when NDK library is loaded, otherwise identical Java math.
     */
    public static int computePackedScorePair(
        boolean localValid,
        boolean opponentValid,
        boolean isShared
    ) {
        if (NativeCBridge.isNativeAvailable()) {
            return NativeCBridge.nativeScorePair(localValid, opponentValid, isShared);
        }
        return computePackedScorePairJava(localValid, opponentValid, isShared);
    }

    public static int computePackedScorePairJava(
        boolean localValid,
        boolean opponentValid,
        boolean isShared
    ) {
        int localScore;
        int opponentScore;
        if (localValid && opponentValid) {
            if (isShared) {
                localScore = SCORE_SHARED;
                opponentScore = SCORE_SHARED;
            } else {
                localScore = SCORE_UNIQUE;
                opponentScore = SCORE_UNIQUE;
            }
        } else if (localValid) {
            localScore = SCORE_UNIQUE;
            opponentScore = SCORE_EMPTY_OR_INVALID;
        } else if (opponentValid) {
            localScore = SCORE_EMPTY_OR_INVALID;
            opponentScore = SCORE_UNIQUE;
        } else {
            localScore = SCORE_EMPTY_OR_INVALID;
            opponentScore = SCORE_EMPTY_OR_INVALID;
        }
        return (localScore << 16) | (opponentScore & 0xFFFF);
    }

    public static int unpackLocalScore(int packed) {
        return (packed >>> 16) & 0xFFFF;
    }

    public static int unpackOpponentScore(int packed) {
        return packed & 0xFFFF;
    }

    public static int computeMatchCoinReward(int playerScore, boolean won, boolean draw) {
        int baseOutcomeCoins = won ? 100 : (draw ? 50 : 10);
        int safePoints = Math.max(0, playerScore);
        return baseOutcomeCoins + safePoints;
    }

    public static int sumScores(int[] scores) {
        if (scores == null || scores.length == 0) {
            return 0;
        }
        int total = 0;
        for (int s : scores) {
            total += Math.max(0, s);
        }
        return total;
    }
}
