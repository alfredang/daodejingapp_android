package com.tertiaryinfotech.daodejing.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.tertiaryinfotech.daodejing.data.DaoDeJingData
import com.tertiaryinfotech.daodejing.model.Chapter
import com.tertiaryinfotech.daodejing.speech.SpeechManager

/** In-tab destinations of the 阅读 (Read) tab. */
sealed interface ReadDestination {
    data object List : ReadDestination
    data object Overview : ReadDestination
    data class Detail(val chapter: Chapter) : ReadDestination
}

// Saveable encoding of ReadDestination: -1 = list, 0 = overview, n = chapter n.
private fun ReadDestination.toSaveable(): Int = when (this) {
    ReadDestination.List -> -1
    ReadDestination.Overview -> 0
    is ReadDestination.Detail -> chapter.number
}

private fun readDestinationFrom(value: Int): ReadDestination = when (value) {
    -1 -> ReadDestination.List
    0 -> ReadDestination.Overview
    else -> DaoDeJingData.allChapters.firstOrNull { it.number == value }
        ?.let { ReadDestination.Detail(it) } ?: ReadDestination.List
}

/** Root bottom-tab navigation: 阅读 (reading) · 反馈 (feedback) · 关于 (about). */
@Composable
fun RootScreen(speech: SpeechManager) {
    var tab by rememberSaveable { mutableIntStateOf(0) }
    var readDestinationCode by rememberSaveable { mutableIntStateOf(-1) }
    val readDestination = readDestinationFrom(readDestinationCode)

    // Hardware/gesture back inside the Read tab pops to the chapter list.
    BackHandler(enabled = tab == 0 && readDestination != ReadDestination.List) {
        if (readDestination is ReadDestination.Detail && speech.speakingChapter != null) speech.stop()
        readDestinationCode = ReadDestination.List.toSaveable()
    }

    Scaffold(
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = tab == 0,
                    onClick = { tab = 0 },
                    icon = { Icon(Icons.AutoMirrored.Filled.MenuBook, contentDescription = "阅读") },
                    label = { Text("阅读") },
                )
                NavigationBarItem(
                    selected = tab == 1,
                    onClick = { tab = 1 },
                    icon = { Icon(Icons.AutoMirrored.Filled.Chat, contentDescription = "反馈") },
                    label = { Text("反馈") },
                )
                NavigationBarItem(
                    selected = tab == 2,
                    onClick = { tab = 2 },
                    icon = { Icon(Icons.Filled.Info, contentDescription = "关于") },
                    label = { Text("关于") },
                )
            }
        },
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(bottom = padding.calculateBottomPadding())) {
            when (tab) {
                0 -> when (val destination = readDestination) {
                    ReadDestination.List -> ChapterListScreen(
                        speech = speech,
                        onOpenOverview = { readDestinationCode = ReadDestination.Overview.toSaveable() },
                        onOpenChapter = { readDestinationCode = ReadDestination.Detail(it).toSaveable() },
                    )
                    ReadDestination.Overview -> OverviewScreen(
                        onBack = { readDestinationCode = ReadDestination.List.toSaveable() },
                    )
                    is ReadDestination.Detail -> ChapterDetailScreen(
                        chapter = destination.chapter,
                        speech = speech,
                        onBack = {
                            if (speech.speakingChapter != null) speech.stop()
                            readDestinationCode = ReadDestination.List.toSaveable()
                        },
                    )
                }
                1 -> FeedbackScreen()
                else -> AboutScreen()
            }
        }
    }
}
