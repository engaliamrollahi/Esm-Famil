package com.example.polyglot.java;

import java.util.Locale;

/**
 * Deterministic Java 11 text kernel powering Persian/Arabic Unicode normalization,
 * digit conversion, Challenger dual-letter checks, and edit-distance matching.
 */
public final class PersianTextKernel {

    private static final char[] PERSIAN_DIGITS = {
        '۰', '۱', '۲', '۳', '۴', '۵', '۶', '۷', '۸', '۹'
    };

    private PersianTextKernel() {
        // Utility class
    }

    public static String normalizePersian(String input) {
        if (input == null) {
            return "";
        }
        String trimmed = input.trim();
        if (trimmed.isEmpty()) {
            return "";
        }
        StringBuilder sb = new StringBuilder(trimmed.length());
        for (int i = 0; i < trimmed.length(); i++) {
            char ch = trimmed.charAt(i);
            switch (ch) {
                case 'آ':
                case 'أ':
                case 'إ':
                case 'ٱ':
                    sb.append('ا');
                    break;
                case 'ك':
                    sb.append('ک');
                    break;
                case 'ي':
                case 'ى':
                case 'ئ':
                    sb.append('ی');
                    break;
                case 'ة':
                case 'ۀ':
                    sb.append('ه');
                    break;
                case '\u0640': // Tatweel
                case '\u200C': // ZWNJ
                case '\u200D': // ZWJ
                    break;
                default:
                    if (isPersianDiacritic(ch) || Character.isWhitespace(ch) || isPunctuationChar(ch)) {
                        // Strip whitespace, diacritics, and punctuation
                    } else {
                        sb.append(Character.toLowerCase(ch));
                    }
                    break;
            }
        }
        return sb.toString();
    }

    private static boolean isPersianDiacritic(char ch) {
        return (ch >= '\u064B' && ch <= '\u065F') || ch == '\u0670';
    }

    private static boolean isPunctuationChar(char ch) {
        int type = Character.getType(ch);
        return type == Character.CONNECTOR_PUNCTUATION
            || type == Character.DASH_PUNCTUATION
            || type == Character.START_PUNCTUATION
            || type == Character.END_PUNCTUATION
            || type == Character.INITIAL_QUOTE_PUNCTUATION
            || type == Character.FINAL_QUOTE_PUNCTUATION
            || type == Character.OTHER_PUNCTUATION;
    }

    public static boolean startsWithTargetLetter(String input, String targetLetter) {
        String normInput = normalizePersian(input);
        String normTarget = normalizePersian(targetLetter);
        if (normInput.isEmpty() || normTarget.isEmpty()) {
            return false;
        }
        return normInput.charAt(0) == normTarget.charAt(0);
    }

    public static boolean isRepeatedGibberish(String normalized) {
        if (normalized == null || normalized.isEmpty()) {
            return false;
        }
        char first = normalized.charAt(0);
        for (int i = 1; i < normalized.length(); i++) {
            if (normalized.charAt(i) != first) {
                return false;
            }
        }
        return true;
    }

    public static boolean containsAllTargetLetters(
        String input,
        String primaryLetter,
        String secondaryLetter
    ) {
        String normInput = normalizePersian(input);
        String normPrimary = normalizePersian(primaryLetter);
        if (normInput.isEmpty() || normPrimary.isEmpty()) {
            return false;
        }
        char primaryChar = normPrimary.charAt(0);
        if (normInput.indexOf(primaryChar) < 0) {
            return false;
        }
        if (secondaryLetter == null || secondaryLetter.trim().isEmpty()) {
            return true;
        }
        String normSecondary = normalizePersian(secondaryLetter);
        if (normSecondary.isEmpty()) {
            return true;
        }
        char secondaryChar = normSecondary.charAt(0);
        if (secondaryChar == primaryChar) {
            int count = 0;
            for (int i = 0; i < normInput.length(); i++) {
                if (normInput.charAt(i) == primaryChar) {
                    count++;
                    if (count >= 2) {
                        return true;
                    }
                }
            }
            return false;
        }
        return normInput.indexOf(secondaryChar) >= 0;
    }

    public static String toPersianDigits(String text) {
        if (text == null || text.isEmpty()) {
            return "";
        }
        StringBuilder sb = new StringBuilder(text.length());
        for (int i = 0; i < text.length(); i++) {
            char ch = text.charAt(i);
            if (ch >= '0' && ch <= '9') {
                sb.append(PERSIAN_DIGITS[ch - '0']);
            } else if (ch >= '\u0660' && ch <= '\u0669') {
                sb.append(PERSIAN_DIGITS[ch - '\u0660']);
            } else {
                sb.append(ch);
            }
        }
        return sb.toString();
    }

    public static int levenshteinDistance(String a, String b) {
        String left = a == null ? "" : a;
        String right = b == null ? "" : b;
        if (left.equals(right)) {
            return 0;
        }
        if (left.isEmpty()) {
            return right.length();
        }
        if (right.isEmpty()) {
            return left.length();
        }
        int n = right.length();
        int[] prev = new int[n + 1];
        int[] curr = new int[n + 1];
        for (int j = 0; j <= n; j++) {
            prev[j] = j;
        }
        for (int i = 1; i <= left.length(); i++) {
            curr[0] = i;
            char lc = left.charAt(i - 1);
            for (int j = 1; j <= n; j++) {
                int cost = (lc == right.charAt(j - 1)) ? 0 : 1;
                int ins = curr[j - 1] + 1;
                int del = prev[j] + 1;
                int sub = prev[j - 1] + cost;
                curr[j] = Math.min(ins, Math.min(del, sub));
            }
            System.arraycopy(curr, 0, prev, 0, n + 1);
        }
        return prev[n];
    }

    public static String diagnosticSummary(String sample) {
        String normalized = normalizePersian(sample);
        return String.format(
            Locale.US,
            "Java11[norm=%s,len=%d]",
            normalized,
            normalized.length()
        );
    }
}
