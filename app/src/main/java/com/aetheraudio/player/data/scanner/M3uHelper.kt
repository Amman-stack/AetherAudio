package com.aetheraudio.player.data.scanner

import com.aetheraudio.player.model.Track
import java.io.File

object M3uHelper {

    fun parseM3u(file: File): List<String> {
        if (!file.exists()) return emptyList()
        val paths = mutableListOf<String>()
        try {
            file.forEachLine { line ->
                val trimmed = line.trim()
                if (trimmed.isNotEmpty() && !trimmed.startsWith("#")) {
                    paths.add(trimmed)
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return paths
    }

    fun exportM3u(destinationFile: File, tracks: List<Track>, playlistName: String): Boolean {
        return try {
            destinationFile.bufferedWriter().use { writer ->
                writer.write("#EXTM3U\n")
                writer.write("#PLAYLIST:$playlistName\n")
                for (track in tracks) {
                    val durationSec = track.durationMs / 1000
                    writer.write("#EXTINF:$durationSec,${track.artist} - ${track.title}\n")
                    writer.write("${track.path}\n")
                }
            }
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }
}
