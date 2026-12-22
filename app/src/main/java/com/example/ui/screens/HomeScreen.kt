package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.local.entity.BookEntity
import com.example.data.local.entity.HadithEntity
import com.example.data.local.entity.QuranReadingProgress
import com.example.data.local.entity.ReaderPreferences
import com.example.data.local.entity.ReadingProgressEntity
import com.example.ui.components.IslamicGeometricDivider
import com.example.ui.components.RubElHizbMedallion
import com.example.ui.components.TahqiqGradeBadge
import com.example.ui.components.parseHexColor
import com.example.ui.components.toBanglaDigits
import com.example.ui.theme.AmiriArabicFontFamily
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldLight
import java.util.Calendar

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HomeScreen(
    books: List<BookEntity>,
    allHadiths: List<HadithEntity>,
    totalIndexedHadiths: Int,
    totalSurahs: Int,
    totalAyahs: Int,
    isSyncing: Boolean,
    preferences: ReaderPreferences,
    readingProgress: ReadingProgressEntity?,
    quranReadingProgress: QuranReadingProgress?,
    onBookClick: (BookEntity) -> Unit,
    onHadithClick: (HadithEntity) -> Unit,
    onOpenQuranClick: () -> Unit,
    onContinueReadingClick: (ReadingProgressEntity) -> Unit,
    onContinueQuranClick: (QuranReadingProgress) -> Unit,
    onSearchBarClick: () -> Unit,
    onTopicClick: (String) -> Unit,
    onTypographySettingsClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    val dayOfYear = remember { Calendar.getInstance().get(Calendar.DAY_OF_YEAR) }
    var shuffleOffset by remember { mutableIntStateOf(0) }

    val featuredCandidates = remember(allHadiths) {
        val rich = allHadiths.filter {
            it.arabicText.isNotBlank() && it.banglaText.isNotBlank() && it.banglaText.length in 30..750
        }
        if (rich.isNotEmpty()) rich else allHadiths
    }
    val featuredHadith = remember(featuredCandidates, dayOfYear, shuffleOffset) {
        if (featuredCandidates.isEmpty()) null
        else featuredCandidates[(dayOfYear + shuffleOffset).mod(featuredCandidates.size)]
    }

    val popularTopics = remember {
        listOf("ঈমান", "সালাত", "ইলম", "ইখলাস", "আখলাক", "তাকওয়া", "পবিত্রতা", "দুআ ও যিকর")
    }

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val gridColumns = if (maxWidth >= 840.dp) 3 else 2

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .testTag("home_lazy_column"),
            contentPadding = PaddingValues(bottom = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // 1. Atmospheric Islamic Arch Hero Banner + Search Trigger
            item {
                HeroSanctuaryHeader(
                    totalBooks = books.size,
                    totalSurahs = if (totalSurahs > 0) totalSurahs else 114,
                    totalIndexedHadiths = if (totalIndexedHadiths > 0) totalIndexedHadiths else books.sumOf { it.hadithCount },
                    onSearchBarClick = onSearchBarClick,
                    onTypographySettingsClick = onTypographySettingsClick
                )
            }

            // 1b. Serene first-launch indexing progress indicator
            if (isSyncing && books.isEmpty()) {
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 1040.dp)
                            .padding(horizontal = 16.dp),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(18.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(28.dp),
                                strokeWidth = 3.dp
                            )
                            Column {
                                Text(
                                    text = "বিশুদ্ধ হাদিস ও আল-কুরআন প্রস্তুত হচ্ছে…",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                                )
                                Text(
                                    text = "প্রথমবার অফলাইন ডেটাবেস ইনডেক্স করা হচ্ছে, এরপর প্রতিবার তাৎক্ষণিক চালু হবে।",
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                )
                            }
                        }
                    }
                }
            }

            // 1c. Daily Study Goal & Reading Comfort Card
            item {
                DailyStudyGoalCard(
                    preferences = preferences,
                    onTypographySettingsClick = onTypographySettingsClick,
                    modifier = Modifier
                        .widthIn(max = 1040.dp)
                        .padding(horizontal = 16.dp)
                )
            }

            // 2. Continue Reading Card (সর্বশেষ পঠিত হাদিস)
            if (readingProgress != null) {
                item {
                    ContinueReadingCard(
                        progress = readingProgress,
                        onClick = { onContinueReadingClick(readingProgress) },
                        modifier = Modifier
                            .widthIn(max = 1040.dp)
                            .padding(horizontal = 16.dp)
                    )
                }
            }

            // 2b. Continue Al-Quran Reading Card (সর্বশেষ পঠিত সূরা)
            if (quranReadingProgress != null) {
                item {
                    ContinueQuranReadingCard(
                        progress = quranReadingProgress,
                        onClick = { onContinueQuranClick(quranReadingProgress) },
                        modifier = Modifier
                            .widthIn(max = 1040.dp)
                            .padding(horizontal = 16.dp)
                    )
                }
            }

            // 3. Al-Quran Sanctuary Quick Access Banner
            item {
                AlQuranQuickAccessCard(
                    totalSurahs = if (totalSurahs > 0) totalSurahs else 114,
                    totalAyahs = if (totalAyahs > 0) totalAyahs else 6236,
                    onClick = onOpenQuranClick,
                    modifier = Modifier
                        .widthIn(max = 1040.dp)
                        .padding(horizontal = 16.dp)
                )
            }

            // 4. Daily Featured Hadith Showcase (আজকের নির্বাচিত হাদিস) + Shuffle
            if (featuredHadith != null) {
                item {
                    FeaturedHadithShowcaseCard(
                        hadith = featuredHadith,
                        canShuffle = featuredCandidates.size > 1,
                        onShuffleClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            shuffleOffset += 1
                        },
                        onReadFullClick = { onHadithClick(featuredHadith) },
                        modifier = Modifier
                            .widthIn(max = 1040.dp)
                            .padding(horizontal = 16.dp)
                    )
                }
            }

            // 5. Topic Explorer Chips (বিষয়ভিত্তিক হাদিস অন্বেষণ)
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 1040.dp)
                        .padding(horizontal = 16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "বিষয়ভিত্তিক হাদিস",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.Bold
                            ),
                            modifier = Modifier.semantics { heading() }
                        )
                        Text(
                            text = "ট্যাপ করে খুঁজুন",
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        popularTopics.forEach { topic ->
                            AssistChip(
                                onClick = { onTopicClick(topic) },
                                label = {
                                    Text(
                                        text = topic,
                                        style = MaterialTheme.typography.labelLarge
                                    )
                                },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Default.AutoAwesome,
                                        contentDescription = null,
                                        tint = GoldAccent,
                                        modifier = Modifier.size(16.dp)
                                    )
                                },
                                colors = AssistChipDefaults.assistChipColors(
                                    containerColor = MaterialTheme.colorScheme.surface
                                ),
                                modifier = Modifier.testTag("topic_chip_$topic")
                            )
                        }
                    }
                }
            }

            // 6. Primary Hadith Books Collection Header
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 1040.dp)
                        .padding(horizontal = 16.dp)
                ) {
                    IslamicGeometricDivider(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(18.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = "বিশুদ্ধ হাদিস গ্রন্থসমূহ",
                                style = MaterialTheme.typography.headlineMedium.copy(
                                    fontWeight = FontWeight.Bold
                                ),
                                modifier = Modifier.semantics { heading() }
                            )
                            Text(
                                text = "অধ্যায় ও পরিচ্ছেদ অনুযায়ী হাদিস অধ্যয়ন করুন",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.primaryContainer
                        ) {
                            Text(
                                text = "${books.size.toBanglaDigits()} টি গ্রন্থ",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                ),
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }

            // 7. Books Grid (2 columns on phones, 3 columns on large tablets)
            val chunkedBooks = books.chunked(gridColumns)
            items(chunkedBooks.size) { rowIndex ->
                val rowBooks = chunkedBooks[rowIndex]
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 1040.dp)
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    rowBooks.forEach { book ->
                        HadithBookGridCard(
                            book = book,
                            onClick = { onBookClick(book) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    repeat(gridColumns - rowBooks.size) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
private fun HeroSanctuaryHeader(
    totalBooks: Int,
    totalSurahs: Int,
    totalIndexedHadiths: Int,
    onSearchBarClick: () -> Unit,
    onTypographySettingsClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp))
            .background(EmeraldDeep)
    ) {
        // Generated Islamic Arch Hero Illustration
        Image(
            painter = painterResource(id = R.drawable.img_hero_islamic_arch_1795332332976),
            contentDescription = "ইসলামিক আর্চ ব্যানার",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .matchParentSize()
        )

        // Rich Emerald-to-Obsidian Gradient Overlay for crisp text contrast
        Box(
            modifier = Modifier
                .matchParentSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            EmeraldDeep.copy(alpha = 0.82f),
                            EmeraldDeep.copy(alpha = 0.90f),
                            EmeraldDeep.copy(alpha = 0.97f)
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 20.dp)
        ) {
            // Top bar with Library summary & Reading Comfort / Typography button
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color.White.copy(alpha = 0.12f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(GoldLight)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "${totalBooks.toBanglaDigits()}টি হাদিস গ্রন্থ • ${totalSurahs.toBanglaDigits()}টি সূরা",
                            style = MaterialTheme.typography.labelLarge.copy(
                                color = Color.White,
                                fontSize = 12.sp
                            )
                        )
                    }
                }

                IconButton(
                    onClick = onTypographySettingsClick,
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.14f))
                        .testTag("home_typography_settings_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Tune,
                        contentDescription = "পাঠের আরাম ও ফন্ট সেটিংস",
                        tint = GoldLight
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ",
                style = MaterialTheme.typography.titleLarge.copy(
                    fontFamily = AmiriArabicFontFamily,
                    fontSize = 24.sp,
                    color = GoldLight
                )
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "আল হাদিস ও আল-কুরআন",
                style = MaterialTheme.typography.displayLarge.copy(
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            )
            Text(
                text = "বিশুদ্ধ হাদিস সংকলন, তাহকীক ও আল-কুরআনের বাংলা অনুবাদ",
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = Color.White.copy(alpha = 0.85f)
                )
            )

            Spacer(modifier = Modifier.height(18.dp))

            // Elevated Search Bar Trigger
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 4.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .clickable { onSearchBarClick() }
                    .testTag("home_search_trigger")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "অনুসন্ধান",
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "হাদিস, কুরআনের আয়াত, রাবী বা বিষয় খুঁজুন…",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        ),
                        modifier = Modifier.weight(1f)
                    )
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Text(
                            text = "${totalIndexedHadiths.toBanglaDigits()}+",
                            style = MaterialTheme.typography.labelLarge.copy(
                                color = MaterialTheme.colorScheme.primary,
                                fontSize = 12.sp
                            ),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AlQuranQuickAccessCard(
    totalSurahs: Int,
    totalAyahs: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .border(
                width = 1.dp,
                color = GoldAccent.copy(alpha = 0.65f),
                shape = RoundedCornerShape(22.dp)
            )
            .clip(RoundedCornerShape(22.dp))
            .clickable { onClick() }
            .testTag("home_quran_quick_card"),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = EmeraldDeep
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Image(
                painter = painterResource(id = R.drawable.img_quran_sanctuary_banner_1795432153972),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.matchParentSize()
            )
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                EmeraldDeep.copy(alpha = 0.94f),
                                EmeraldDeep.copy(alpha = 0.85f),
                                EmeraldDeep.copy(alpha = 0.76f)
                            )
                        )
                    )
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 18.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    RubElHizbMedallion(
                        label = "কুরআন",
                        size = 50.dp,
                        primaryColor = GoldLight,
                        accentColor = GoldAccent
                    )
                    Spacer(modifier = Modifier.width(14.dp))
                    Column {
                        Text(
                            text = "আল-কুরআনুল কারীম (বাংলা অনুবাদ)",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "${totalSurahs.toBanglaDigits()} টি সূরা • ${totalAyahs.toBanglaDigits()} টি আয়াত • সূরা ও আয়াত জাম্প",
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = GoldLight
                            )
                        )
                    }
                }
                Text(
                    text = "القرآن",
                    style = MaterialTheme.typography.displayMedium.copy(
                        color = GoldLight,
                        fontSize = 24.sp
                    )
                )
            }
        }
    }
}

@Composable
private fun DailyStudyGoalCard(
    preferences: ReaderPreferences,
    onTypographySettingsClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val progressFraction = (preferences.dailyReadCount.toFloat() / preferences.dailyGoalCount.coerceAtLeast(1).toFloat())
        .coerceIn(0f, 1f)

    Card(
        modifier = modifier
            .fillMaxWidth()
            .border(
                width = 1.dp,
                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.55f),
                shape = RoundedCornerShape(18.dp)
            )
            .testTag("daily_study_goal_card"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "আজকের অধ্যয়ন লক্ষ্য • ${preferences.dailyReadCount.toBanglaDigits()}/${preferences.dailyGoalCount.toBanglaDigits()} পঠিত",
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    )
                    Text(
                        text = "সক্রিয় থিম: ${preferences.themeMode.titleBn} • ${preferences.arabicFontStyle.titleBn} ও ${preferences.banglaFontStyle.titleBn}",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    )
                }
                AssistChip(
                    onClick = onTypographySettingsClick,
                    label = { Text("ফন্ট ও থিম") },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Tune,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            androidx.compose.material3.LinearProgressIndicator(
                progress = { progressFraction },
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(50))
            )
        }
    }
}

@Composable
private fun ContinueReadingCard(
    progress: ReadingProgressEntity,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable { onClick() }
            .semantics(mergeDescendants = true) {}
            .testTag("continue_reading_card"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.History,
                        contentDescription = null,
                        tint = Color.White
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = "সর্বশেষ পঠিত হাদিস থেকে শুরু করুন",
                        style = MaterialTheme.typography.labelLarge.copy(
                            color = MaterialTheme.colorScheme.primary
                        )
                    )
                    Text(
                        text = "${progress.bookTitleBn} • ${progress.chapterTitleBn}",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "হাদিস নং ${progress.hadithNumber.toBanglaDigits()}",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    )
                }
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = "পড়ুন",
                tint = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
private fun ContinueQuranReadingCard(
    progress: QuranReadingProgress,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .border(
                width = 1.dp,
                color = GoldAccent.copy(alpha = 0.35f),
                shape = RoundedCornerShape(18.dp)
            )
            .clip(RoundedCornerShape(18.dp))
            .clickable { onClick() }
            .semantics(mergeDescendants = true) {}
            .testTag("continue_quran_reading_card"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(EmeraldDeep),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.AutoStories,
                        contentDescription = null,
                        tint = GoldLight
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = "সর্বশেষ তিলাওয়াতকৃত সূরা",
                        style = MaterialTheme.typography.labelLarge.copy(
                            color = MaterialTheme.colorScheme.secondary
                        )
                    )
                    Text(
                        text = "সূরা ${progress.surahNameBn} • আয়াত ${progress.ayahNumber.toBanglaDigits()}",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = "তিলাওয়াত চালিয়ে যান",
                tint = MaterialTheme.colorScheme.secondary
            )
        }
    }
}

@Composable
private fun FeaturedHadithShowcaseCard(
    hadith: HadithEntity,
    canShuffle: Boolean,
    onShuffleClick: () -> Unit,
    onReadFullClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .border(
                width = 1.dp,
                color = GoldAccent.copy(alpha = 0.45f),
                shape = RoundedCornerShape(22.dp)
            )
            .clip(RoundedCornerShape(22.dp))
            .clickable { onReadFullClick() }
            .testTag("featured_daily_hadith_card"),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = null,
                        tint = GoldAccent,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "আজকের নির্বাচিত হাদিস",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    TahqiqGradeBadge(
                        gradeBn = hadith.gradeBn,
                        gradeType = hadith.gradeType
                    )
                    if (canShuffle) {
                        IconButton(
                            onClick = onShuffleClick,
                            modifier = Modifier.testTag("shuffle_daily_hadith_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = "অন্য হাদিস দেখুন",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = hadith.arabicText,
                style = MaterialTheme.typography.displayMedium.copy(
                    fontFamily = AmiriArabicFontFamily,
                    fontSize = 23.sp,
                    lineHeight = 38.sp,
                    textAlign = TextAlign.Right,
                    textDirection = TextDirection.Rtl,
                    color = MaterialTheme.colorScheme.onSurface
                ),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = hadith.banglaText,
                style = MaterialTheme.typography.bodyLarge.copy(
                    color = MaterialTheme.colorScheme.onSurface
                ),
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = listOf(hadith.narratorBn, hadith.internationalNumber)
                        .filter { it.isNotBlank() }
                        .joinToString(" • "),
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.Medium
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "ব্যাখ্যাসহ পড়ুন",
                        style = MaterialTheme.typography.labelLarge.copy(
                            color = MaterialTheme.colorScheme.primary
                        )
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun HadithBookGridCard(
    book: BookEntity,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accentColor = remember(book.accentHex) { parseHexColor(book.accentHex) }

    Card(
        modifier = modifier
            .border(
                width = 1.dp,
                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.55f),
                shape = RoundedCornerShape(20.dp)
            )
            .clip(RoundedCornerShape(20.dp))
            .clickable { onClick() }
            .semantics(mergeDescendants = true) {}
            .testTag("book_card_${book.id}"),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                RubElHizbMedallion(
                    label = book.bookCode,
                    size = 44.dp,
                    primaryColor = accentColor,
                    accentColor = GoldAccent
                )
                Text(
                    text = book.titleAr,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = AmiriArabicFontFamily,
                        fontSize = 19.sp,
                        color = accentColor
                    )
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = book.titleBn,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Text(
                text = book.authorBn,
                style = MaterialTheme.typography.bodySmall.copy(
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(10.dp))

            Surface(
                shape = RoundedCornerShape(10.dp),
                color = accentColor.copy(alpha = 0.10f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${book.chapterCount.toBanglaDigits()} অধ্যায়",
                        style = MaterialTheme.typography.labelLarge.copy(
                            color = accentColor,
                            fontSize = 12.sp
                        )
                    )
                    Text(
                        text = "${book.hadithCount.toBanglaDigits()} হাদিস",
                        style = MaterialTheme.typography.labelLarge.copy(
                            color = accentColor,
                            fontSize = 12.sp
                        )
                    )
                }
            }
        }
    }
}
