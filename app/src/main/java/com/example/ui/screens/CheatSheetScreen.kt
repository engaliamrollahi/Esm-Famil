package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Spellcheck
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ai.AiTtsController
import com.example.ai.GeminiWordFinderUiState
import com.example.data.EnglishWordBank
import com.example.data.VariantTextHelper
import com.example.data.WordBank
import com.example.model.Category
import com.example.model.PERSIAN_ALPHABET
import com.example.model.PersianTextHelper
import com.example.ui.components.Game3DSurfaceCard
import com.example.ui.components.GeminiWordFinderCard
import com.example.ui.components.LetterTileBadge
import com.example.ui.components.cardFilterChipColors
import com.example.ui.components.cardInnerSurfaceColor
import com.example.ui.components.cardOutlinedTextFieldColors
import com.example.ui.components.cardSurfaceAccent
import com.example.ui.components.categoryIcon
import com.example.ui.localization.currentAppLanguage
import com.example.ui.localization.formatNum
import com.example.ui.localization.title
import com.example.ui.localization.tr
import com.example.ui.theme.CarvedWoodInk
import com.example.ui.theme.CarvedWoodLip
import com.example.ui.theme.CarvedWoodTop
import com.example.ui.theme.EmeraldPlay
import com.example.ui.theme.PersianTeal
import com.example.ui.theme.RoyalGold
import kotlinx.coroutines.launch

private enum class LibraryScriptMode(
    val titleFa: String,
    val titleEn: String,
) {
    PERSIAN("فارسی", "Persian"),
    FINGLISH("فینگلیش", "Finglish"),
    ENGLISH("انگلیسی", "English"),
}

private data class LibraryWordEntry(
    val copyWord: String,
    val primaryLabel: String,
    val secondaryHint: String? = null,
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CheatSheetScreen(
    onShowMessage: (String) -> Unit,
    onPlayTapSound: () -> Unit,
    geminiWordFinderState: GeminiWordFinderUiState = GeminiWordFinderUiState.Idle,
    onAskGeminiWords: (targetLetter: String, scriptModeLabel: String, categoryFilter: Category?) -> Unit = { _, _, _ -> },
    onStreamGeminiTips: (targetLetter: String, scriptModeLabel: String, categoryFilter: Category?) -> Unit = { _, _, _ -> },
    onClearGeminiWords: () -> Unit = {},
    ttsController: AiTtsController? = null,
    modifier: Modifier = Modifier,
) {
    var selectedLetter by rememberSaveable { mutableStateOf("ا") }
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var selectedCategoryFilter by rememberSaveable { mutableStateOf<Category?>(null) }
    var scriptMode by rememberSaveable { mutableStateOf(LibraryScriptMode.PERSIAN) }
    val clipboardManager = LocalClipboardManager.current
    val scope = rememberCoroutineScope()
    val lang = currentAppLanguage()

    val mappedEnglishLetter = remember(selectedLetter) {
        VariantTextHelper.persianToEnglishLetter(selectedLetter)
    }

    val normalizedQuery = PersianTextHelper.normalize(searchQuery)
    val latinQuery = searchQuery.trim().lowercase()

    val filteredCategories = remember(selectedLetter, normalizedQuery, latinQuery, selectedCategoryFilter, scriptMode, lang) {
        Category.entries.mapNotNull { category ->
            if (selectedCategoryFilter != null && selectedCategoryFilter != category) {
                return@mapNotNull null
            }
            val rawEntries: List<LibraryWordEntry> = when (scriptMode) {
                LibraryScriptMode.PERSIAN -> {
                    WordBank.getEntries(selectedLetter, category).map { word ->
                        LibraryWordEntry(copyWord = word, primaryLabel = word)
                    }
                }
                LibraryScriptMode.FINGLISH -> {
                    WordBank.getEntries(selectedLetter, category).map { faWord ->
                        val finglish = VariantTextHelper.persianToFinglish(faWord)
                        LibraryWordEntry(
                            copyWord = finglish,
                            primaryLabel = finglish,
                            secondaryHint = faWord,
                        )
                    }
                }
                LibraryScriptMode.ENGLISH -> {
                    EnglishWordBank.getEntries(mappedEnglishLetter, category).map { enWord ->
                        LibraryWordEntry(copyWord = enWord, primaryLabel = enWord)
                    }
                }
            }

            val matching = if (searchQuery.isBlank()) {
                rawEntries
            } else {
                val categoryMatches = PersianTextHelper.normalize(category.titleFa).contains(normalizedQuery) ||
                    category.title(lang).lowercase().contains(latinQuery)
                if (categoryMatches) {
                    rawEntries
                } else {
                    rawEntries.filter { entry ->
                        PersianTextHelper.normalize(entry.primaryLabel).contains(normalizedQuery) ||
                            entry.primaryLabel.lowercase().contains(latinQuery) ||
                            (entry.secondaryHint != null && PersianTextHelper.normalize(entry.secondaryHint).contains(normalizedQuery))
                    }
                }
            }
            if (matching.isEmpty()) null else category to matching
        }
    }

    Box(
        contentAlignment = Alignment.TopCenter,
        modifier = modifier.fillMaxSize(),
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 720.dp)
                .fillMaxSize()
                .padding(top = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Game3DSurfaceCard(
                cornerRadius = 18.dp,
                contentPadding = 12.dp,
                infoTitle = tr("راهنمای کتابخانه کلمات و تقلب", "Word Library & Study Guide"),
                infoBody = tr(
                    "حالت فارسی، فینگلیش یا انگلیسی را انتخاب کنید، حرف الفبا را برگزینید یا در کادر جستجو تایپ کنید. با لمس هر کلمه یا دکمه کپی، کلمه مستقیماً در حافظه کپی می‌شود و در بالای لیست می‌توانید از کلمه‌ساز هوش مصنوعی هم کمک بگیرید.",
                    "Pick Persian, Finglish, or English mode, choose a letter or search bar, and tap any word pill to copy it—plus use the AI Word Finder at the top of the list.",
                ),
                infoTestTag = "cheat_header_info_btn",
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .testTag("cheat_controls_card"),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(end = 26.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    LetterTileBadge(letter = selectedLetter, size = 48.dp)
                    if (scriptMode == LibraryScriptMode.ENGLISH) {
                        LetterTileBadge(letter = mappedEnglishLetter, size = 48.dp)
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoStories,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp),
                            )
                            Text(
                                text = tr("کتابخانه کلمات اسم فامیل", "Esm Famil Word Library"),
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                        val subtitleText = when (scriptMode) {
                            LibraryScriptMode.PERSIAN -> tr(
                                "پیشنهادهای فارسی برای تمام ۲۰ بخش حرف «$selectedLetter»",
                                "Persian examples across all 20 categories for «$selectedLetter»",
                            )
                            LibraryScriptMode.FINGLISH -> tr(
                                "مثال‌های فینگلیش + معادل فارسی برای حرف «$selectedLetter»",
                                "Finglish + Persian examples for «$selectedLetter»",
                            )
                            LibraryScriptMode.ENGLISH -> tr(
                                "کلمات انگلیسی حرف «$selectedLetter» ← معادل «$mappedEnglishLetter»",
                                "English examples for «$selectedLetter» → «$mappedEnglishLetter»",
                            )
                        }
                        Text(
                            text = subtitleText,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }

                // Library Mode Selector: Persian / Finglish / English
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    LibraryScriptMode.entries.forEach { mode ->
                        val selected = scriptMode == mode
                        val modeIcon = when (mode) {
                            LibraryScriptMode.PERSIAN -> Icons.Rounded.Spellcheck
                            LibraryScriptMode.FINGLISH -> Icons.Rounded.Translate
                            LibraryScriptMode.ENGLISH -> Icons.Rounded.Language
                        }
                        val accent = when (mode) {
                            LibraryScriptMode.PERSIAN -> EmeraldPlay
                            LibraryScriptMode.FINGLISH -> PersianTeal
                            LibraryScriptMode.ENGLISH -> RoyalGold
                        }
                        FilterChip(
                            selected = selected,
                            onClick = {
                                onPlayTapSound()
                                scriptMode = mode
                            },
                            leadingIcon = {
                                Icon(modeIcon, contentDescription = null, modifier = Modifier.size(16.dp))
                            },
                            label = {
                                Text(
                                    text = tr(mode.titleFa, mode.titleEn),
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                )
                            },
                            colors = cardFilterChipColors(selectedAccent = cardSurfaceAccent(accent)),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("cheat_mode_${mode.name.lowercase()}"),
                        )
                    }
                }

                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text(tr("جستجو در کلمات فارسی، فینگلیش، انگلیسی یا بخش...", "Search Persian, Finglish, English words or categories...")) },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(Icons.Rounded.Clear, contentDescription = tr("پاک کردن جستجو", "Clear search"))
                            }
                        }
                    },
                    singleLine = true,
                    colors = cardOutlinedTextFieldColors(),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("cheat_search_field"),
                )

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.testTag("cheat_letter_row"),
                ) {
                    items(PERSIAN_ALPHABET) { letter ->
                        val isSelected = letter == selectedLetter
                        Surface(
                            onClick = {
                                onPlayTapSound()
                                selectedLetter = letter
                            },
                            shape = RoundedCornerShape(12.dp),
                            color = if (isSelected) CarvedWoodTop else cardInnerSurfaceColor(),
                            border = BorderStroke(
                                if (isSelected) 2.dp else 1.dp,
                                if (isSelected) CarvedWoodLip else MaterialTheme.colorScheme.outline.copy(alpha = 0.45f),
                            ),
                            shadowElevation = if (isSelected) 3.dp else 0.dp,
                            modifier = Modifier
                                .size(width = 44.dp, height = 44.dp)
                                .testTag("cheat_letter_$letter"),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = letter,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (isSelected) CarvedWoodInk else MaterialTheme.colorScheme.onSurface,
                                )
                            }
                        }
                    }
                }

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    item {
                        FilterChip(
                            selected = selectedCategoryFilter == null,
                            onClick = {
                                onPlayTapSound()
                                selectedCategoryFilter = null
                            },
                            colors = cardFilterChipColors(),
                            label = { Text(tr("همه ۲۰ بخش", "All 20 Categories")) },
                        )
                    }
                    items(Category.entries) { category ->
                        FilterChip(
                            selected = selectedCategoryFilter == category,
                            onClick = {
                                onPlayTapSound()
                                selectedCategoryFilter = if (selectedCategoryFilter == category) null else category
                            },
                            colors = cardFilterChipColors(),
                            label = { Text(category.title(lang)) },
                        )
                    }
                }
            }

            if (filteredCategories.isEmpty()) {
                LazyColumn(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier.fillMaxSize(),
                ) {
                    item(key = "gemini_word_finder_empty") {
                        GeminiWordFinderCard(
                            selectedLetter = selectedLetter,
                            scriptLabel = tr(scriptMode.titleFa, scriptMode.titleEn),
                            selectedCategory = selectedCategoryFilter,
                            state = geminiWordFinderState,
                            onSuggestWords = {
                                onAskGeminiWords(selectedLetter, scriptMode.name, selectedCategoryFilter)
                            },
                            onStreamTips = {
                                onStreamGeminiTips(selectedLetter, scriptMode.name, selectedCategoryFilter)
                            },
                            onCopyWord = { word ->
                                onPlayTapSound()
                                clipboardManager.setText(AnnotatedString(word))
                                scope.launch {
                                    onShowMessage(
                                        tr(lang, "کلمه «$word» کپی شد.", "Copied «$word» to clipboard.")
                                    )
                                }
                            },
                            onClear = onClearGeminiWords,
                            ttsController = ttsController,
                        )
                    }
                    item {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                        ) {
                            Text(
                                text = tr(
                                    "موردی با این جستجو برای حرف «$selectedLetter» پیدا نشد.",
                                    "No matches found for letter «$selectedLetter».",
                                ),
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxSize(),
                ) {
                    item(key = "gemini_word_finder") {
                        GeminiWordFinderCard(
                            selectedLetter = selectedLetter,
                            scriptLabel = tr(scriptMode.titleFa, scriptMode.titleEn),
                            selectedCategory = selectedCategoryFilter,
                            state = geminiWordFinderState,
                            onSuggestWords = {
                                onAskGeminiWords(selectedLetter, scriptMode.name, selectedCategoryFilter)
                            },
                            onStreamTips = {
                                onStreamGeminiTips(selectedLetter, scriptMode.name, selectedCategoryFilter)
                            },
                            onCopyWord = { word ->
                                onPlayTapSound()
                                clipboardManager.setText(AnnotatedString(word))
                                scope.launch {
                                    onShowMessage(
                                        tr(lang, "کلمه «$word» کپی شد.", "Copied «$word» to clipboard.")
                                    )
                                }
                            },
                            onClear = onClearGeminiWords,
                            ttsController = ttsController,
                        )
                    }
                    items(
                        items = filteredCategories,
                        key = { (cat, _) -> "${scriptMode.name}_${selectedLetter}_${cat.id}" },
                    ) { (category, entries) ->
                        Game3DSurfaceCard(
                            cornerRadius = 18.dp,
                            contentPadding = 14.dp,
                            infoTitle = tr("کلمات پیشنهادی ${category.title(lang)}", "${category.title(lang)} Word Suggestions"),
                            infoBody = tr(
                                "کلمات آماده این دسته‌بندی برای حرف «$selectedLetter» در حالت ${tr(scriptMode.titleFa, scriptMode.titleEn)}. با لمس هر کلمه بلافاصله کپی می‌شود تا در تمرین یا راهنمایی سریع استفاده کنید.",
                                "Curated words for ${category.title(lang)} on letter «$selectedLetter» in ${tr(scriptMode.titleFa, scriptMode.titleEn)} mode. Tap any word chip to copy it instantly.",
                            ),
                            infoTestTag = "cheat_card_${category.id}_info_btn",
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("cheat_card_${category.id}"),
                        ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(end = 26.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        Surface(
                                            shape = RoundedCornerShape(10.dp),
                                            color = MaterialTheme.colorScheme.primaryContainer,
                                            modifier = Modifier.size(34.dp),
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Icon(
                                                    imageVector = categoryIcon(category),
                                                    contentDescription = null,
                                                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                                    modifier = Modifier.size(18.dp),
                                                )
                                            }
                                        }
                                        Text(
                                            text = category.title(lang),
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                        )
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(999.dp),
                                        color = MaterialTheme.colorScheme.secondaryContainer,
                                    ) {
                                        Text(
                                            text = tr(
                                                "${formatNum(entries.size)} مورد",
                                                "${formatNum(entries.size)} items",
                                            ),
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                        )
                                    }
                                }

                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    entries.forEachIndexed { idx, entry ->
                                        val copiedMsg = tr("«${entry.copyWord}» کپی شد", "Copied «${entry.copyWord}»")
                                        Surface(
                                            onClick = {
                                                onPlayTapSound()
                                                clipboardManager.setText(AnnotatedString(entry.copyWord))
                                                scope.launch {
                                                    onShowMessage(copiedMsg)
                                                }
                                            },
                                            shape = RoundedCornerShape(10.dp),
                                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.75f),
                                            border = BorderStroke(
                                                1.dp,
                                                MaterialTheme.colorScheme.outline.copy(alpha = 0.3f),
                                            ),
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                            ) {
                                                val displayLabel = if (entry.secondaryHint != null) {
                                                    "${formatNum(idx + 1)}. ${entry.primaryLabel} (${entry.secondaryHint})"
                                                } else {
                                                    "${formatNum(idx + 1)}. ${entry.primaryLabel}"
                                                }
                                                Text(
                                                    text = displayLabel,
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    fontWeight = FontWeight.Medium,
                                                )
                                                Icon(
                                                    imageVector = Icons.Rounded.ContentCopy,
                                                    contentDescription = tr("کپی", "Copy"),
                                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    modifier = Modifier.size(14.dp),
                                                )
                                            }
                                        }
                                    }
                                }
                        }
                    }
                    item { Spacer(modifier = Modifier.height(12.dp)) }
                }
            }
        }
    }
}
