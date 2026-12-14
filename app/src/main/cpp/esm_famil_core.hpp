#ifndef ESM_FAMIL_CORE_HPP
#define ESM_FAMIL_CORE_HPP

#include <cstdint>
#include <string>

#ifdef __cplusplus
namespace esmfamil {

struct ScorePairResult {
    int32_t localScore;
    int32_t opponentScore;
};

class ScoringEngine {
public:
    static ScorePairResult computePair(bool localValid, bool opponentValid, bool isShared);
    static int32_t editDistance(const std::string& left, const std::string& right);
    static int32_t computeCoinBonus(int32_t roundScore, bool won, bool draw);
};

} // namespace esmfamil

extern "C" {
#endif

int32_t esmfamil_c_score_pair_packed(int local_valid, int opponent_valid, int is_shared);
int32_t esmfamil_c_edit_distance(const char* left_utf8, const char* right_utf8);
const char* esmfamil_c_engine_banner(void);

#ifdef __cplusplus
}
#endif

#endif // ESM_FAMIL_CORE_HPP
