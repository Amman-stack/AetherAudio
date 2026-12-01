package com.aetheraudio.player.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tracks")
data class Track(
    @PrimaryKey val id: Long,
    val title: String,
    val artist: String,
    val album: String,
    val albumId: Long,
    val durationMs: Long,
    val path: String,
    val sizeBytes: Long,
    val mimeType: String,
    val bitrate: Int = 0,         // in kbps e.g. 2304
    val sampleRate: Int = 44100,  // e.g. 96000
    val bitDepth: Int = 16,       // e.g. 24
    val formatBadge: String = "FLAC", // FLAC, WAV, MP3, M4A, OGG, OPUS
    val dateAdded: Long = 0L,
    val folderPath: String = "",
    val lyricsPath: String? = null
) {
    val audioSpecsDisplay: String
        get() {
            val rateKHz = sampleRate / 1000.0
            val rateStr = if (rateKHz % 1.0 == 0.0) "${rateKHz.toInt()} kHz" else "%.1f kHz".format(rateKHz)
            val kbpsStr = if (bitrate > 0) " • %,d kbps".format(bitrate) else ""
            return "$formatBadge • ${bitDepth}-bit / $rateStr • Direct$kbpsStr"
        }

    val durationDisplay: String
        get() {
            val totalSeconds = (durationMs / 1000).coerceAtLeast(0)
            val minutes = totalSeconds / 60
            val seconds = totalSeconds % 60
            return "%02d:%02d".format(minutes, seconds)
        }
}
