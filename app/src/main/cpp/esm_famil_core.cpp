#include "esm_famil_core.hpp"
#include <algorithm>
#include <vector>

namespace esmfamil {

ScorePairResult ScoringEngine::computePair(bool localValid, bool opponentValid, bool isShared) {
    if (localValid && opponentValid) {
        if (isShared) {
            return {5, 5};
        }
        return {10, 10};
    }
    if (localValid) {
        return {10, 0};
    }
    if (opponentValid) {
        return {0, 10};
    }
    return {0, 0};
}

int32_t ScoringEngine::editDistance(const std::string& left, const std::string& right) {
    if (left == right) {
        return 0;
    }
    if (left.empty()) {
        return static_cast<int32_t>(right.size());
    }
    if (right.empty()) {
        return static_cast<int32_t>(left.size());
    }
    const size_t n = right.size();
    std::vector<int32_t> prev(n + 1);
    std::vector<int32_t> curr(n + 1);
    for (size_t j = 0; j <= n; ++j) {
        prev[j] = static_cast<int32_t>(j);
    }
    for (size_t i = 1; i <= left.size(); ++i) {
        curr[0] = static_cast<int32_t>(i);
        for (size_t j = 1; j <= n; ++j) {
            int32_t cost = (left[i - 1] == right[j - 1]) ? 0 : 1;
            int32_t ins = curr[j - 1] + 1;
            int32_t del = prev[j] + 1;
            int32_t sub = prev[j - 1] + cost;
            curr[j] = std::min(ins, std::min(del, sub));
        }
        std::copy(curr.begin(), curr.end(), prev.begin());
    }
    return prev[n];
}

int32_t ScoringEngine::computeCoinBonus(int32_t roundScore, bool won, bool draw) {
    int32_t base = won ? 100 : (draw ? 50 : 10);
    return base + std::max<int32_t>(0, roundScore);
}

} // namespace esmfamil

extern "C" {

int32_t esmfamil_c_score_pair_packed(int local_valid, int opponent_valid, int is_shared) {
    esmfamil::ScorePairResult res = esmfamil::ScoringEngine::computePair(
        local_valid != 0,
        opponent_valid != 0,
        is_shared != 0
    );
    return ((res.localScore & 0xFFFF) << 16) | (res.opponentScore & 0xFFFF);
}

int32_t esmfamil_c_edit_distance(const char* left_utf8, const char* right_utf8) {
    std::string left = left_utf8 ? left_utf8 : "";
    std::string right = right_utf8 ? right_utf8 : "";
    return esmfamil::ScoringEngine::editDistance(left, right);
}

const char* esmfamil_c_engine_banner(void) {
    return "EsmFamil Native C11 + C++17 Engine (NDK Active)";
}

} // extern "C"
