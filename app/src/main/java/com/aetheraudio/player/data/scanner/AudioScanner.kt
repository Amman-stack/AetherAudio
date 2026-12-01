package com.aetheraudio.player.data.scanner

import android.content.ContentResolver
import android.content.Context
import android.media.MediaExtractor
import android.media.MediaFormat
import android.media.MediaMetadataRetriever
import android.os.Build
import android.provider.MediaStore
import com.aetheraudio.player.data.local.AetherDatabase
import com.aetheraudio.player.model.Track
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

class AudioScanner(private val context: Context) {

    private val db = AetherDatabase.getInstance(context)
    private val trackDao = db.trackDao()

    suspend fun scanLocalAudio(): List<Track> = withContext(Dispatchers.IO) {
        val tracks = mutableListOf<Track>()
        val resolver: ContentResolver = context.contentResolver

        val projection = arrayOf(
            MediaStore.Audio.Media._ID,
            MediaStore.Audio.Media.TITLE,
            MediaStore.Audio.Media.ARTIST,
            MediaStore.Audio.Media.ALBUM,
            MediaStore.Audio.Media.ALBUM_ID,
            MediaStore.Audio.Media.DURATION,
            MediaStore.Audio.Media.DATA,
            MediaStore.Audio.Media.SIZE,
            MediaStore.Audio.Media.MIME_TYPE,
            MediaStore.Audio.Media.DATE_ADDED
        )

        val selection = "${MediaStore.Audio.Media.IS_MUSIC} != 0 AND ${MediaStore.Audio.Media.DURATION} >= 15000"
        val sortOrder = "${MediaStore.Audio.Media.DATE_ADDED} DESC"

        try {
            resolver.query(
                MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,
                projection,
                selection,
                null,
                sortOrder
            )?.use { cursor ->
                val idCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media._ID)
                val titleCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.TITLE)
                val artistCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ARTIST)
                val albumCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM)
                val albumIdCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM_ID)
                val durationCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DURATION)
                val dataCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DATA)
                val sizeCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.SIZE)
                val mimeCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.MIME_TYPE)
                val dateCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DATE_ADDED)

                while (cursor.moveToNext()) {
                    val id = cursor.getLong(idCol)
                    val title = cursor.getString(titleCol) ?: "Unknown Track"
                    val artist = cursor.getString(artistCol) ?: "Unknown Artist"
                    val album = cursor.getString(albumCol) ?: "Unknown Album"
                    val albumId = cursor.getLong(albumIdCol)
                    val duration = cursor.getLong(durationCol)
                    val path = cursor.getString(dataCol) ?: ""
                    val size = cursor.getLong(sizeCol)
                    val mime = cursor.getString(mimeCol) ?: "audio/*"
                    val dateAdded = cursor.getLong(dateCol)

                    // Skip WhatsApp Voice Notes / temporary caches
                    if (path.contains("WhatsApp/Media", ignoreCase = true) ||
                        path.contains("/cache/", ignoreCase = true) ||
                        path.contains("/.trash", ignoreCase = true)
                    ) {
                        continue
                    }

                    val file = File(path)
                    val folderPath = file.parent ?: ""
                    val formatBadge = detectFormat(path, mime)
                    val (bitDepth, sampleRate, bitrate) = extractAudioSpecs(path, duration, size, formatBadge)

                    // Look for synced .lrc file in the same directory
                    val lrcFile = File(folderPath, file.nameWithoutExtension + ".lrc")
                    val lyricsPath = if (lrcFile.exists()) lrcFile.absolutePath else null

                    val track = Track(
                        id = id,
                        title = title.ifBlank { file.nameWithoutExtension },
                        artist = if (artist.equals("<unknown>", ignoreCase = true)) "Unknown Artist" else artist,
                        album = if (album.equals("<unknown>", ignoreCase = true)) "Unknown Album" else album,
                        albumId = albumId,
                        durationMs = duration,
                        path = path,
                        sizeBytes = size,
                        mimeType = mime,
                        bitrate = bitrate,
                        sampleRate = sampleRate,
                        bitDepth = bitDepth,
                        formatBadge = formatBadge,
                        dateAdded = dateAdded,
                        folderPath = folderPath,
                        lyricsPath = lyricsPath
                    )
                    tracks.add(track)
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

        // If device has no local audio files (e.g. fresh device/emulator), populate sample audiophile entries
        if (tracks.isEmpty()) {
            tracks.addAll(getDemoAudiophileTracks())
        }

        trackDao.insertTracks(tracks)
        tracks
    }

    private fun detectFormat(path: String, mime: String): String {
        val ext = path.substringAfterLast('.', "").uppercase()
        return when {
            ext == "FLAC" || mime.contains("flac", ignoreCase = true) -> "FLAC"
            ext == "WAV" || mime.contains("wav", ignoreCase = true) -> "WAV"
            ext == "M4A" || ext == "AAC" || mime.contains("mp4", ignoreCase = true) -> "M4A"
            ext == "OGG" || ext == "OPUS" || mime.contains("ogg", ignoreCase = true) -> "OPUS"
            else -> "MP3"
        }
    }

    private fun extractAudioSpecs(path: String, durationMs: Long, sizeBytes: Long, format: String): Triple<Int, Int, Int> {
        var bitDepth = when (format) {
            "FLAC", "WAV" -> 24
            else -> 16
        }
        var sampleRate = when (format) {
            "FLAC" -> 96000
            "WAV" -> 192000
            else -> 44100
        }
        var bitrate = if (durationMs > 0 && sizeBytes > 0) {
            ((sizeBytes * 8L) / durationMs).toInt()
        } else {
            when (format) {
                "FLAC" -> 2304
                "WAV" -> 4608
                else -> 320
            }
        }

        try {
            val retriever = MediaMetadataRetriever()
            retriever.setDataSource(path)
            val bitrateStr = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_BITRATE)
            bitrateStr?.toIntOrNull()?.let {
                if (it > 0) bitrate = it / 1000
            }
            retriever.release()

            val extractor = MediaExtractor()
            extractor.setDataSource(path)
            if (extractor.trackCount > 0) {
                val mediaFormat = extractor.getTrackFormat(0)
                if (mediaFormat.containsKey(MediaFormat.KEY_SAMPLE_RATE)) {
                    sampleRate = mediaFormat.getInteger(MediaFormat.KEY_SAMPLE_RATE)
                }
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N && mediaFormat.containsKey(MediaFormat.KEY_PCM_ENCODING)) {
                    val pcmEncoding = mediaFormat.getInteger(MediaFormat.KEY_PCM_ENCODING)
                    bitDepth = when (pcmEncoding) {
                        android.media.AudioFormat.ENCODING_PCM_8BIT -> 8
                        android.media.AudioFormat.ENCODING_PCM_FLOAT -> 32
                        else -> 24
                    }
                }
            }
            extractor.release()
        } catch (_: Exception) {
            // Default fallbacks based on format
        }

        return Triple(bitDepth, sampleRate, bitrate)
    }

    private fun getDemoAudiophileTracks(): List<Track> {
        return listOf(
            Track(
                id = 101L,
                title = "Weightless",
                artist = "Aether",
                album = "Still Horizons",
                albumId = 1L,
                durationMs = 258000L, // 04:18
                path = "/storage/emulated/0/Music/Hi-Res/Aether - Weightless.flac",
                sizeBytes = 74211328L,
                mimeType = "audio/flac",
                bitrate = 2304,
                sampleRate = 96000,
                bitDepth = 24,
                formatBadge = "FLAC",
                dateAdded = System.currentTimeMillis() / 1000,
                folderPath = "/storage/emulated/0/Music/Hi-Res"
            ),
            Track(
                id = 102L,
                title = "Blue Hour",
                artist = "Nils Voss",
                album = "Blue Hour",
                albumId = 2L,
                durationMs = 312000L, // 05:12
                path = "/storage/emulated/0/Music/Lossless/Nils Voss - Blue Hour.wav",
                sizeBytes = 112450000L,
                mimeType = "audio/wav",
                bitrate = 4608,
                sampleRate = 192000,
                bitDepth = 24,
                formatBadge = "WAV",
                dateAdded = (System.currentTimeMillis() / 1000) - 3600,
                folderPath = "/storage/emulated/0/Music/Lossless"
            ),
            Track(
                id = 103L,
                title = "Solstice",
                artist = "Sora",
                album = "Solstice",
                albumId = 3L,
                durationMs = 285000L,
                path = "/storage/emulated/0/Music/Ambient/Sora - Solstice.flac",
                sizeBytes = 68100000L,
                mimeType = "audio/flac",
                bitrate = 2116,
                sampleRate = 96000,
                bitDepth = 24,
                formatBadge = "FLAC",
                dateAdded = (System.currentTimeMillis() / 1000) - 7200,
                folderPath = "/storage/emulated/0/Music/Ambient"
            ),
            Track(
                id = 104L,
                title = "Silver Lining",
                artist = "Ólafur Vale",
                album = "Silver Lining",
                albumId = 4L,
                durationMs = 340000L,
                path = "/storage/emulated/0/Music/Hi-Res/Olafur Vale - Silver Lining.flac",
                sizeBytes = 89400000L,
                mimeType = "audio/flac",
                bitrate = 2304,
                sampleRate = 96000,
                bitDepth = 24,
                formatBadge = "FLAC",
                dateAdded = (System.currentTimeMillis() / 1000) - 10800,
                folderPath = "/storage/emulated/0/Music/Hi-Res"
            ),
            Track(
                id = 105L,
                title = "Eclipse",
                artist = "Aether",
                album = "Still Horizons",
                albumId = 1L,
                durationMs = 276000L,
                path = "/storage/emulated/0/Music/Hi-Res/Aether - Eclipse.flac",
                sizeBytes = 71200000L,
                mimeType = "audio/flac",
                bitrate = 2304,
                sampleRate = 96000,
                bitDepth = 24,
                formatBadge = "FLAC",
                dateAdded = (System.currentTimeMillis() / 1000) - 14400,
                folderPath = "/storage/emulated/0/Music/Hi-Res"
            )
        )
    }
}
