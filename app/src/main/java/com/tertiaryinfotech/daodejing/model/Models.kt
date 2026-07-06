package com.tertiaryinfotech.daodejing.model

/** One chapter of the 道德经 with original text and a plain-language explanation. */
data class Chapter(
    val number: Int,          // 1...81
    val subtitle: String,     // e.g. "道之本源"
    val original: String,     // 原文
    val explanation: String,  // 讲解
) {
    val title: String get() = "第${number}章"
}

/** A thematic grouping of chapters (the six sections of the book). */
data class BookSection(
    val title: String,        // e.g. "一、核心总纲"
    val range: String,        // e.g. "道经 1–3 章"
    val chapters: List<Chapter>,
)

/** A titled paragraph for the overview screen (核心思想 / 当代价值). */
data class OverviewItem(
    val title: String,
    val body: String,
)
