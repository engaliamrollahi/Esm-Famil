package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.AppLanguage
import com.example.model.GameAvatarGenre
import com.example.model.GameCharacterCatalog
import com.example.model.GameCharacterHero
import com.example.model.GameFranchise
import com.example.model.PlayerAvatar
import com.example.ui.localization.currentAppLanguage
import com.example.ui.localization.formatNum
import com.example.ui.localization.tr
import com.example.ui.localization.trTone
import com.example.ui.theme.PersianTeal
import com.example.ui.theme.RoyalGold

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CategorizedGameAvatarPicker(
    selectedHeroId: String,
    selectedAvatar: PlayerAvatar,
    onSelectHero: (GameCharacterHero) -> Unit,
    modifier: Modifier = Modifier,
) {
    val lang = currentAppLanguage()
    val currentHero = remember(selectedHeroId, selectedAvatar) {
        GameCharacterCatalog.byId(selectedHeroId)
            ?: if (selectedAvatar.isGameCharacter) {
                GameCharacterCatalog.defaultHeroForLegacyAvatar(selectedAvatar)
            } else {
                null
            }
    }

    var selectedGenre by remember {
        mutableStateOf(currentHero?.genre ?: GameAvatarGenre.ACTION)
    }
    var selectedFranchise by remember {
        mutableStateOf(currentHero?.franchise ?: GameFranchise.CALL_OF_DUTY)
    }

    val franchisesInGenre = remember(selectedGenre) {
        GameCharacterCatalog.franchisesFor(selectedGenre)
    }
    if (selectedFranchise !in franchisesInGenre && franchisesInGenre.isNotEmpty()) {
        selectedFranchise = franchisesInGenre.first()
    }
    val charactersInFranchise = remember(selectedFranchise) {
        GameCharacterCatalog.charactersFor(selectedFranchise)
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("categorized_game_avatar_picker"),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Icon(
                imageVector = Icons.Rounded.SportsEsports,
                contentDescription = null,
                tint = PersianTeal,
                modifier = Modifier.size(20.dp),
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = trTone(
                        lang,
                        "آواتارهای بازی بر اساس ژانر و بازی معروف (${formatNum(GameCharacterCatalog.allCharacters.size)} قهرمان)",
                        "قهرمان‌های گیم بر اساس ژانر و بازی (${formatNum(GameCharacterCatalog.allCharacters.size)} کاراکتر خفن 🎮)",
                        "Game Avatars by Genre & Franchise (${GameCharacterCatalog.allCharacters.size} Heroes)",
                    ),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = tr(
                        "ابتدا ژانر (اکشن، استراتژیک یا ماجراجویی) و سپس بازی مورد نظر را انتخاب کنید:",
                        "Pick a genre (Action, Strategy, Adventure), then select a game & character:",
                    ),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        // 1. Genre Selector Tabs (اکشن / استراتژیک / ماجراجویی)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            GameAvatarGenre.entries.forEach { genre ->
                val isSelected = selectedGenre == genre
                val accent = Color(genre.accentHex)
                val icon = when (genre) {
                    GameAvatarGenre.ACTION -> Icons.Rounded.LocalFireDepartment
                    GameAvatarGenre.STRATEGY -> Icons.Rounded.Shield
                    GameAvatarGenre.ADVENTURE -> Icons.Rounded.Explore
                }
                val label = when (lang) {
                    AppLanguage.PERSIAN -> genre.titleFa
                    AppLanguage.PERSIAN_SLANG -> genre.titleSlangFa
                    AppLanguage.ENGLISH -> genre.titleEn
                }
                val count = remember(genre) { GameCharacterCatalog.charactersForGenre(genre).size }
                FilterChip(
                    selected = isSelected,
                    onClick = {
                        selectedGenre = genre
                        val firstFranchise = GameCharacterCatalog.franchisesFor(genre).firstOrNull()
                        if (firstFranchise != null) selectedFranchise = firstFranchise
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                        )
                    },
                    label = {
                        Text(
                            text = "$label (${formatNum(count)})",
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = accent.copy(alpha = 0.18f),
                        selectedLabelColor = accent,
                        selectedLeadingIconColor = accent,
                    ),
                    modifier = Modifier.testTag("genre_tab_${genre.id}"),
                )
            }
        }

        // 2. Franchise Sub-Tabs under Selected Genre (e.g. کال اف دیوتی, خدای جنگ, ...)
        Text(
            text = tr(
                "بازی‌های معروف ژانر ${selectedGenre.titleFa}:",
                "Famous ${selectedGenre.titleEn} Games:",
            ),
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.primary,
        )

        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            franchisesInGenre.forEach { franchise ->
                val selected = selectedFranchise == franchise
                val title = if (lang == AppLanguage.ENGLISH) franchise.titleEn else franchise.titleFa
                val heroCount = remember(franchise) { GameCharacterCatalog.charactersFor(franchise).size }
                val fColor = Color(franchise.accentHex)
                Surface(
                    onClick = { selectedFranchise = franchise },
                    shape = RoundedCornerShape(12.dp),
                    color = if (selected) fColor else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                    border = BorderStroke(
                        width = if (selected) 1.5.dp else 1.dp,
                        color = if (selected) RoyalGold else MaterialTheme.colorScheme.outlineVariant,
                    ),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("franchise_chip_${franchise.id}"),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                    ) {
                        Text(
                            text = "$title (${formatNum(heroCount)})",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }
            }
        }

        // 3. Character Cards inside Selected Game
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            charactersInFranchise.forEach { hero ->
                val isSelected = currentHero?.id == hero.id
                val heroName = if (lang == AppLanguage.ENGLISH) hero.nameEn else hero.nameFa
                val heroRole = if (lang == AppLanguage.ENGLISH) hero.roleEn else hero.roleFa
                Surface(
                    onClick = { onSelectHero(hero) },
                    shape = RoundedCornerShape(16.dp),
                    color = if (isSelected) {
                        Color(hero.primaryHex).copy(alpha = 0.16f)
                    } else {
                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.36f)
                    },
                    border = BorderStroke(
                        width = if (isSelected) 2.dp else 1.dp,
                        color = if (isSelected) RoyalGold else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f),
                    ),
                    modifier = Modifier
                        .width(104.dp)
                        .minimumInteractiveComponentSize()
                        .testTag("hero_avatar_card_${hero.id}"),
                ) {
                    Box(modifier = Modifier.padding(horizontal = 6.dp, vertical = 9.dp)) {
                        if (isSelected) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = tr("انتخاب شده", "Selected"),
                                tint = RoyalGold,
                                modifier = Modifier
                                    .size(16.dp)
                                    .align(Alignment.TopEnd),
                            )
                        }
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(5.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            GameCharacterPortrait3D(
                                hero = hero,
                                size = 54.dp,
                            )
                            Text(
                                text = heroName,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Bold,
                                textAlign = TextAlign.Center,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = heroRole,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }
        }
    }
}
