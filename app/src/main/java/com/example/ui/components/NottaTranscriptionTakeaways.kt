package com.example.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ai.GeminiVoiceService
import com.example.ai.TranscriptionResult
import com.example.ui.theme.BibleLeatherBorder
import com.example.ui.theme.BibleLeatherCard
import com.example.ui.theme.BibleLeatherElevated
import com.example.ui.theme.BibleLeatherSurface
import com.example.ui.theme.GoldBorder
import com.example.ui.theme.GoldBorderStrong
import com.example.ui.theme.GoldFoil
import com.example.ui.theme.GoldFoilBright
import com.example.ui.theme.GoldFoilDark
import com.example.ui.theme.GoldGlow
import com.example.ui.theme.SacredEmerald
import com.example.ui.theme.WarmBibleTextMuted
import com.example.ui.theme.WarmBibleTextSecondary
import com.example.ui.theme.WarmBibleWhite

@Composable
fun NottaTranscriptionTakeaways(
    result: TranscriptionResult,
    selectedTranslationLanguage: String,
    translatedTakeaways: List<String>?,
    isTranslating: Boolean,
    onSelectTranslationLanguage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var selectedTab by remember { mutableIntStateOf(0) } // 0: Key Takeaways & Reflection, 1: Timeline Transcript
    var isDropdownExpanded by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(BibleLeatherCard)
            .border(1.5.dp, GoldBorder, RoundedCornerShape(22.dp))
            .padding(18.dp)
            .testTag("transcription_and_takeaways_section")
    ) {
        // Notta Header & Sermon Title
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                // Auto-Detected Language Badge
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(GoldGlow)
                            .border(1.dp, GoldBorder, RoundedCornerShape(8.dp))
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Language,
                                contentDescription = null,
                                tint = GoldFoil,
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = "Spoken: ${result.detectedLanguage}",
                                color = GoldFoilBright,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Text(
                        text = "100+ Languages Auto-Detected",
                        color = WarmBibleTextMuted,
                        fontSize = 11.sp
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = result.title,
                    color = WarmBibleWhite,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.3.sp
                )
            }

            // Share Action
            IconButton(
                onClick = {
                    shareSermon(
                        context = context,
                        title = result.title,
                        transcription = result.transcription,
                        takeaways = translatedTakeaways ?: result.takeaways,
                        detectedLang = result.detectedLanguage,
                        scriptures = result.scriptures
                    )
                },
                modifier = Modifier.testTag("share_summary_button")
            ) {
                Icon(
                    imageVector = Icons.Default.Share,
                    contentDescription = "Share Sermon",
                    tint = GoldFoil
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Notta Tabs: [Key Takeaways & Reflection] vs [Full Audio Transcription]
        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = BibleLeatherSurface,
            contentColor = GoldFoil,
            indicator = { tabPositions ->
                TabRowDefaults.SecondaryIndicator(
                    Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                    color = GoldFoil,
                    height = 2.5.dp
                )
            },
            modifier = Modifier
                .clip(RoundedCornerShape(12.dp))
                .border(1.dp, GoldBorder, RoundedCornerShape(12.dp))
        ) {
            Tab(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                text = {
                    Text(
                        text = "Key Takeaways",
                        fontSize = 13.sp,
                        fontWeight = if (selectedTab == 0) FontWeight.Bold else FontWeight.Medium,
                        color = if (selectedTab == 0) GoldFoil else WarmBibleTextSecondary
                    )
                }
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                text = {
                    Text(
                        text = "Full Transcription",
                        fontSize = 13.sp,
                        fontWeight = if (selectedTab == 1) FontWeight.Bold else FontWeight.Medium,
                        color = if (selectedTab == 1) GoldFoil else WarmBibleTextSecondary
                    )
                }
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (selectedTab == 0) {
            // TAB 0: KEY TAKEAWAYS & REFLECTIONS WITH TRANSLATION DROPDOWN
            Column {
                // Multilingual Translation Selector Toolbar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(BibleLeatherSurface)
                        .border(1.dp, GoldBorder, RoundedCornerShape(14.dp))
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Translate,
                            contentDescription = "Translate",
                            tint = GoldFoil,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Translate to:",
                            color = WarmBibleTextSecondary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }

                    // Language Selector Dropdown
                    Box {
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(BibleLeatherElevated)
                                .border(1.dp, GoldBorder, RoundedCornerShape(8.dp))
                                .clickable { isDropdownExpanded = true }
                                .padding(horizontal = 10.dp, vertical = 5.dp)
                                .testTag("language_selector_dropdown"),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = selectedTranslationLanguage,
                                color = GoldFoilBright,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(
                                imageVector = Icons.Default.ExpandMore,
                                contentDescription = "Select Language",
                                tint = GoldFoil,
                                modifier = Modifier.size(16.dp)
                            )
                        }

                        DropdownMenu(
                            expanded = isDropdownExpanded,
                            onDismissRequest = { isDropdownExpanded = false },
                            modifier = Modifier
                                .background(BibleLeatherCard)
                                .border(1.dp, GoldBorder, RoundedCornerShape(8.dp))
                        ) {
                            GeminiVoiceService.SUPPORTED_TRANSLATION_LANGUAGES.forEach { lang ->
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            text = lang,
                                            color = if (lang == selectedTranslationLanguage) GoldFoil else WarmBibleWhite,
                                            fontWeight = if (lang == selectedTranslationLanguage) FontWeight.Bold else FontWeight.Normal,
                                            fontSize = 13.sp
                                        )
                                    },
                                    onClick = {
                                        isDropdownExpanded = false
                                        onSelectTranslationLanguage(lang)
                                    }
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Translation in progress indicator
                if (isTranslating) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 10.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CircularProgressIndicator(
                            color = GoldFoil,
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "Translating takeaways to $selectedTranslationLanguage with Gemini...",
                            color = GoldFoilBright,
                            fontSize = 12.sp
                        )
                    }
                }

                // Display Takeaways (original or translated)
                val displayTakeaways = translatedTakeaways ?: result.takeaways
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(BibleLeatherSurface)
                        .border(1.dp, GoldBorder, RoundedCornerShape(16.dp))
                        .padding(16.dp)
                        .testTag("key_takeaways_card")
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            SacredCrossIcon(size = 16.dp)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (translatedTakeaways != null) {
                                    "Key Takeaways ($selectedTranslationLanguage)"
                                } else {
                                    "Bullet-Point Key Takeaways"
                                },
                                color = WarmBibleWhite,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }

                        IconButton(
                            onClick = {
                                val text = displayTakeaways.joinToString("\n") { "• $it" }
                                copyToClipboard(context, "Sermon Takeaways", text)
                            },
                            modifier = Modifier.size(28.dp).testTag("copy_takeaways_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.ContentCopy,
                                contentDescription = "Copy Takeaways",
                                tint = GoldFoil,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    displayTakeaways.forEachIndexed { idx, point ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Box(
                                modifier = Modifier
                                    .padding(top = 6.dp)
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(GoldFoil)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = point,
                                color = WarmBibleWhite,
                                fontSize = 13.5.sp,
                                lineHeight = 21.sp,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("takeaway_item_$idx")
                            )
                        }
                    }
                }

                // Scripture References Card
                if (result.scriptures.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(14.dp))
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(BibleLeatherSurface)
                            .border(1.dp, GoldBorder, RoundedCornerShape(16.dp))
                            .padding(14.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.MenuBook,
                                contentDescription = null,
                                tint = GoldFoil,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Scriptures Referenced",
                                color = WarmBibleWhite,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            result.scriptures.forEach { ref ->
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(GoldGlow)
                                        .border(1.dp, GoldBorder, RoundedCornerShape(8.dp))
                                        .padding(horizontal = 9.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = ref,
                                        color = GoldFoilBright,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                            }
                        }
                    }
                }
            }
        } else {
            // TAB 1: NOTTA-STYLE TIMELINE FULL TRANSCRIPTION
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(BibleLeatherSurface)
                    .border(1.dp, GoldBorder, RoundedCornerShape(16.dp))
                    .padding(16.dp)
                    .testTag("full_transcription_card")
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.RecordVoiceOver,
                            contentDescription = null,
                            tint = GoldFoil,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = "Full Audio Transcription",
                                color = WarmBibleWhite,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "Verbatim in original ${result.detectedLanguage}",
                                color = GoldFoilBright,
                                fontSize = 11.sp
                            )
                        }
                    }

                    IconButton(
                        onClick = { copyToClipboard(context, "Full Transcription", result.transcription) },
                        modifier = Modifier.size(28.dp).testTag("copy_transcription_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.ContentCopy,
                            contentDescription = "Copy Transcription",
                            tint = GoldFoil,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Notta timeline segment view
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(BibleLeatherCard)
                        .border(1.dp, BibleLeatherBorder, RoundedCornerShape(12.dp))
                        .padding(14.dp)
                ) {
                    Column {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Pastor / Speaker (Original Audio)",
                                color = GoldFoil,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "00:00",
                                color = WarmBibleTextMuted,
                                fontSize = 11.sp,
                                fontFamily = FontFamily.Monospace
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = result.transcription.ifBlank { "No speech detected in sermon audio." },
                            color = WarmBibleWhite,
                            fontSize = 13.5.sp,
                            lineHeight = 22.sp,
                            modifier = Modifier.testTag("transcription_text")
                        )
                    }
                }
            }
        }
    }
}

private fun copyToClipboard(context: Context, label: String, text: String) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    val clip = ClipData.newPlainText(label, text)
    clipboard.setPrimaryClip(clip)
    Toast.makeText(context, "$label copied to clipboard", Toast.LENGTH_SHORT).show()
}

private fun shareSermon(
    context: Context,
    title: String,
    transcription: String,
    takeaways: List<String>,
    detectedLang: String,
    scriptures: List<String>
) {
    val formattedTakeaways = takeaways.joinToString("\n") { "• $it" }
    val scripturesText = if (scriptures.isNotEmpty()) {
        "\n=== SCRIPTURE REFERENCES ===\n${scriptures.joinToString(", ")}\n"
    } else ""

    val fullMessage = """
        † CHURCH NOTES: $title
        Spoken Language: $detectedLang
        $scripturesText
        === SERMON TAKEAWAYS & REFLECTIONS ===
        $formattedTakeaways
        
        === FULL AUDIO TRANSCRIPTION ===
        $transcription
        
        Transcribed with Church Notes AI
    """.trimIndent()

    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, "Church Notes: $title")
        putExtra(Intent.EXTRA_TEXT, fullMessage)
    }
    context.startActivity(Intent.createChooser(intent, "Share Sermon Notes"))
}
