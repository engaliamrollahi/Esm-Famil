# Offline Python 3 Analytics & Telemetry Script for Esm Famil
# Bundled in app/src/main/assets/polyglot/esm_famil_analytics.py
# Compatible both with CPython 3 verification and the on-device Polyglot Python evaluator.

def compute_mastery_index(wins, games_played, avg_accuracy_pct, hint_count):
    safe_games = max(1, games_played)
    win_rate = (wins * 100) // safe_games
    penalty = min(25, hint_count * 2)
    raw = (win_rate * 45 + avg_accuracy_pct * 55) // 100 - penalty
    return max(0, min(100, raw))

def recommend_timer_seconds(avg_seconds_per_word, category_count):
    estimated = avg_seconds_per_word * max(1, category_count) + 15
    if estimated <= 65:
        return 60
    elif estimated <= 105:
        return 90
    elif estimated <= 150:
        return 120
    else:
        return 180

def compute_combo_xp(valid_count, round_score, is_challenger):
    base = valid_count * 5 + max(0, round_score) // 2
    if is_challenger:
        return base + 25
    return base
