package com.aetheraudio.player.data.scanner

import com.aetheraudio.player.model.LyricsLine
import java.io.File
import java.util.regex.Pattern

object LrcParser {
    private val TIME_TAG_REGEX = Pattern.compile("\\[(\\d{2}):(\\d{2})(?:\\.(\\d{2,3}))?\\]")

    fun parse(lrcFile: File): List<LyricsLine> {
        if (!lrcFile.exists() || !lrcFile.canRead()) return emptyList()
        val lines = mutableListOf<LyricsLine>()

        try {
            lrcFile.forEachLine { line ->
                val matcher = TIME_TAG_REGEX.matcher(line)
                var lastEnd = 0
                val timestamps = mutableListOf<Long>()

                while (matcher.find()) {
                    val minutes = matcher.group(1)?.toLongOrNull() ?: 0L
                    val seconds = matcher.group(2)?.toLongOrNull() ?: 0L
                    val fractionStr = matcher.group(3) ?: "0"
                    val millis = when (fractionStr.length) {
                        2 -> (fractionStr.toLongOrNull() ?: 0L) * 10
                        3 -> fractionStr.toLongOrNull() ?: 0L
                        else -> 0L
                    }
                    val totalMs = minutes * 60 * 1000 + seconds * 1000 + millis
                    timestamps.add(totalMs)
                    lastEnd = matcher.end()
                }

                val text = line.substring(lastEnd).trim()
                if (text.isNotEmpty() || timestamps.isNotEmpty()) {
                    for (ts in timestamps) {
                        lines.add(LyricsLine(timeMs = ts, text = text))
                    }
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

        return lines.sortedBy { it.timeMs }
    }
}
