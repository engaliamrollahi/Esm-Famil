// Offline ES6 JavaScript Rules & Hint Helper Module for Esm Famil (Executed via Rhino Engine)
// Strictly bundled offline in app/src/main/assets/polyglot/esm_famil_rules.js (no dynamic remote code).

function buildSmartHintClue(word, revealCount) {
    if (!word) return "";
    var clean = String(word).trim();
    if (clean.length <= 2) return clean;
    var count = Math.max(1, Math.min(clean.length - 1, revealCount || 2));
    var visible = clean.substring(0, count);
    var masked = "";
    for (var i = count; i < clean.length; i++) {
        masked += (clean.charAt(i) === " ") ? " " : "•";
    }
    return visible + masked;
}

function scoreFinglishReadability(latinText) {
    if (!latinText) return 0;
    var cleaned = String(latinText).trim().toLowerCase().replace(/[^a-z]/g, "");
    if (cleaned.length < 2) return 0;
    var vowels = cleaned.match(/[aeiouy]/g);
    var vowelCount = vowels ? vowels.length : 0;
    var ratio = vowelCount / cleaned.length;
    var baseScore = Math.min(100, cleaned.length * 11 + Math.round(ratio * 45));
    if (/(sh|ch|kh|gh|zh)/.test(cleaned)) {
        baseScore = Math.min(100, baseScore + 10);
    }
    return baseScore;
}

function evaluateRoundGrade(validCount, totalCategories, elapsedSeconds) {
    var total = Math.max(1, Number(totalCategories) || 20);
    var valid = Math.max(0, Math.min(total, Number(validCount) || 0));
    var accuracy = Math.round((valid * 100) / total);
    var speedBonus = elapsedSeconds > 0 && elapsedSeconds <= 45 ? 10 : (elapsedSeconds <= 90 ? 5 : 0);
    var combined = Math.min(100, accuracy + speedBonus);
    if (combined >= 90) return "S";
    if (combined >= 75) return "A";
    if (combined >= 55) return "B";
    if (combined >= 35) return "C";
    return "D";
}

function runJsSelfTest(sampleWord) {
    var clue = buildSmartHintClue(sampleWord || "تهران", 2);
    var grade = evaluateRoundGrade(18, 20, 42);
    return "JS-ES6[clue=" + clue + ",grade=" + grade + ",fScore=" + scoreFinglishReadability("shiraz") + "]";
}
