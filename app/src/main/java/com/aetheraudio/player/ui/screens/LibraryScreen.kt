package com.aetheraudio.player.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Sort
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Equalizer
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aetheraudio.player.model.Album
import com.aetheraudio.player.model.FolderItem
import com.aetheraudio.player.model.PlaybackState
import com.aetheraudio.player.model.ThemeSettings
import com.aetheraudio.player.model.Track
import com.aetheraudio.player.ui.components.AlbumArtwork
import com.aetheraudio.player.ui.components.GlassCard
import com.aetheraudio.player.ui.components.MiniPlayer
import com.aetheraudio.player.ui.theme.AmberGold
import com.aetheraudio.player.ui.theme.GlassBorderColor
import com.aetheraudio.player.ui.theme.GlassBorderSubtle
import com.aetheraudio.player.ui.theme.GlassCardBackground
import com.aetheraudio.player.ui.theme.IceBlue
import com.aetheraudio.player.ui.theme.TextMuted
import com.aetheraudio.player.ui.theme.TextPrimary
import com.aetheraudio.player.ui.theme.TextSecondary
import com.aetheraudio.player.ui.theme.getVisualModeBackground

@Composable
fun LibraryScreen(
    totalTracksCount: Int,
    totalSizeBytes: Long,
    recentFolders: List<FolderItem>,
    allAlbums: List<Album>,
    allTracks: List<Track>,
    playbackState: PlaybackState,
    themeSettings: ThemeSettings,
    searchQuery: String,
    selectedFilterChip: String,
    onSearchChange: (String) -> Unit,
    onSelectFilterChip: (String) -> Unit,
    onAlbumClick: (Album) -> Unit,
    onFolderClick: (FolderItem) -> Unit,
    onTrackClick: (Track) -> Unit,
    onMiniPlayerClick: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onSkipNext: () -> Unit,
    onNavigateTab: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val focusManager = LocalFocusManager.current
    var sortMode by remember { mutableIntStateOf(0) } // 0: Title, 1: Tracks, 2: Hi-Res

    val sizeDisplay = when {
        totalSizeBytes >= 1024L * 1024L * 1024L -> {
            val gb = totalSizeBytes.toDouble() / (1024.0 * 1024.0 * 1024.0)
            "%.1f GB".format(gb)
        }
        totalSizeBytes > 0L -> {
            val mb = (totalSizeBytes / (1024L * 1024L)).coerceAtLeast(1L)
            "$mb MB"
        }
        else -> "64 GB"
    }
    val tracksCount = if (totalTracksCount > 0) totalTracksCount else allTracks.size

    val baseFolders = if (recentFolders.isNotEmpty()) recentFolders else listOf(
        FolderItem("/Music/Hi-Res", "Hi-Res Favorites", 128),
        FolderItem("/Music/Ambient", "Late Night", 86),
        FolderItem("/Music/Lossless", "Studio Masters", 42)
    )

    val baseAlbums = if (allAlbums.isNotEmpty()) allAlbums else listOf(
        Album(1L, "Still Horizons", "Aether", 12, "FLAC"),
        Album(2L, "Blue Hour", "Nils Voss", 8, "WAV"),
        Album(3L, "Solstice", "Sora", 10, "FLAC"),
        Album(4L, "Silver Lining", "Ólafur Vale", 9, "FLAC")
    )

    val filteredTracks = remember(allTracks, searchQuery, selectedFilterChip) {
        val byQuery = if (searchQuery.isBlank()) {
            allTracks
        } else {
            allTracks.filter {
                it.title.contains(searchQuery, ignoreCase = true) ||
                it.artist.contains(searchQuery, ignoreCase = true) ||
                it.album.contains(searchQuery, ignoreCase = true) ||
                it.formatBadge.contains(searchQuery, ignoreCase = true) ||
                it.path.contains(searchQuery, ignoreCase = true)
            }
        }
        if (selectedFilterChip == "Hi-Res") {
            byQuery.filter { it.formatBadge == "FLAC" || it.formatBadge == "WAV" || it.bitDepth >= 24 }
        } else {
            byQuery
        }
    }

    val filteredFolders = remember(baseFolders, searchQuery) {
        if (searchQuery.isBlank()) baseFolders
        else baseFolders.filter {
            it.folderName.contains(searchQuery, ignoreCase = true) ||
            it.folderPath.contains(searchQuery, ignoreCase = true)
        }
    }

    val filteredAlbums = remember(baseAlbums, searchQuery, selectedFilterChip, sortMode) {
        var list = if (searchQuery.isBlank()) {
            baseAlbums
        } else {
            baseAlbums.filter {
                it.title.contains(searchQuery, ignoreCase = true) ||
                it.artist.contains(searchQuery, ignoreCase = true) ||
                it.formatBadge.contains(searchQuery, ignoreCase = true)
            }
        }
        if (selectedFilterChip == "Hi-Res") {
            list = list.filter { it.formatBadge == "FLAC" || it.formatBadge == "WAV" }
        }
        when (sortMode) {
            1 -> list.sortedByDescending { it.trackCount }
            2 -> list.sortedBy { if (it.formatBadge == "FLAC" || it.formatBadge == "WAV") 0 else 1 }
            else -> list.sortedBy { it.title }
        }
    }

    val artistsMap = remember(filteredTracks) {
        filteredTracks.groupBy { it.artist }.entries.sortedBy { it.key }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(getVisualModeBackground(themeSettings.visualMode))
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = if (playbackState.currentTrack != null) 144.dp else 72.dp)
        ) {
            // 1. iOS Large Title Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Library",
                        color = TextPrimary,
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = (-0.5).sp
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "%,d Tracks • %s Offline • Lossless".format(tracksCount, sizeDisplay),
                        color = TextSecondary,
                        fontSize = 12.5.sp
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = { onNavigateTab("Search") },
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(Color(0x441E242C), CircleShape)
                            .border(0.8.dp, GlassBorderSubtle, CircleShape)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Search,
                            contentDescription = "Full Search",
                            tint = TextPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(10.dp))

                    IconButton(
                        onClick = { onNavigateTab("Audio Engine") },
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(Color(0x441E242C), CircleShape)
                            .border(0.8.dp, GlassBorderSubtle, CircleShape)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.LightMode,
                            contentDescription = "Theme & Audio Engine",
                            tint = AmberGold,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            // 2. Real Interactive iPhone-style Frosted Search Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 6.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(Color(0x9914181E), RoundedCornerShape(18.dp))
                    .border(
                        width = 0.8.dp,
                        color = if (searchQuery.isNotEmpty()) AmberGold.copy(alpha = 0.6f) else GlassBorderSubtle,
                        shape = RoundedCornerShape(18.dp)
                    )
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Filled.Search,
                    contentDescription = "Search",
                    tint = if (searchQuery.isNotEmpty()) AmberGold else TextMuted,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Box(modifier = Modifier.weight(1f)) {
                    if (searchQuery.isEmpty()) {
                        Text(
                            text = "Search songs, albums, folders...",
                            color = TextMuted,
                            fontSize = 14.sp
                        )
                    }
                    BasicTextField(
                        value = searchQuery,
                        onValueChange = onSearchChange,
                        singleLine = true,
                        textStyle = TextStyle(
                            color = TextPrimary,
                            fontSize = 14.sp
                        ),
                        cursorBrush = SolidColor(AmberGold),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                        keyboardActions = KeyboardActions(
                            onSearch = { focusManager.clearFocus() }
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                if (searchQuery.isNotEmpty()) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = "Clear search",
                        tint = TextSecondary,
                        modifier = Modifier
                            .size(18.dp)
                            .clip(CircleShape)
                            .clickable {
                                onSearchChange("")
                                focusManager.clearFocus()
                            }
                    )
                }
            }

            // 3. Horizontal Filter Chips
            val filterChips = listOf("All", "Folders", "Albums", "Artists", "Hi-Res")
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 18.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                filterChips.forEach { chip ->
                    val isSelected = chip == selectedFilterChip
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(
                                if (isSelected) Color(0x38E5A95D) else Color(0x66181D24),
                                CircleShape
                            )
                            .border(
                                0.9.dp,
                                if (isSelected) AmberGold else GlassBorderSubtle,
                                CircleShape
                            )
                            .clickable { onSelectFilterChip(chip) }
                            .padding(horizontal = 16.dp, vertical = 7.dp)
                    ) {
                        Text(
                            text = chip,
                            color = if (isSelected) AmberGold else TextSecondary,
                            fontSize = 12.5.sp,
                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
                        )
                    }
                }
            }

            // 4. Main Content Area (switches dynamically with Search & Filter Chips!)
            if (selectedFilterChip == "Artists") {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(top = 6.dp, bottom = 18.dp)
                ) {
                    items(artistsMap) { (artistName, artistTracks) ->
                        GlassCard(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(18.dp),
                            onClick = {
                                artistTracks.firstOrNull()?.let { onTrackClick(it) }
                            }
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(CircleShape)
                                        .background(Color(0x33E5A95D)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Person,
                                        contentDescription = null,
                                        tint = AmberGold,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = artistName,
                                        color = TextPrimary,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${artistTracks.size} tracks",
                                        color = TextSecondary,
                                        fontSize = 12.sp
                                    )
                                }
                                Icon(
                                    imageVector = Icons.Filled.PlayArrow,
                                    contentDescription = "Play artist",
                                    tint = AmberGold
                                )
                            }
                        }
                    }
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 18.dp),
                    contentPadding = PaddingValues(bottom = 18.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Live Matching Tracks section when user types in Home Search Box
                    if (searchQuery.isNotBlank()) {
                        item(span = { GridItemSpan(2) }) {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                Text(
                                    text = "Matching Tracks (${filteredTracks.size})",
                                    color = AmberGold,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(top = 4.dp, bottom = 8.dp)
                                )
                                if (filteredTracks.isEmpty()) {
                                    Text(
                                        text = "No tracks match \"$searchQuery\"",
                                        color = TextMuted,
                                        fontSize = 13.sp,
                                        modifier = Modifier.padding(bottom = 8.dp)
                                    )
                                } else {
                                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        filteredTracks.take(6).forEach { track ->
                                            InlineSearchTrackRow(
                                                track = track,
                                                onClick = { onTrackClick(track) }
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(10.dp))
                                }
                            }
                        }
                    }

                    // Recent Folders section (shown on All or Folders chip)
                    if ((selectedFilterChip == "All" || selectedFilterChip == "Folders") && filteredFolders.isNotEmpty()) {
                        item(span = { GridItemSpan(2) }) {
                            Column {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 4.dp, bottom = 8.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Recent Folders",
                                        color = TextPrimary,
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "View all",
                                        color = AmberGold,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        modifier = Modifier.clickable { onNavigateTab("Folders") }
                                    )
                                }

                                LazyRow(
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    modifier = Modifier.padding(bottom = 6.dp)
                                ) {
                                    items(filteredFolders) { folder ->
                                        FolderCardItem(
                                            folder = folder,
                                            onClick = { onFolderClick(folder) }
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // All Albums header
                    item(span = { GridItemSpan(2) }) {
                        val sortLabel = when (sortMode) {
                            1 -> "Tracks"
                            2 -> "Hi-Res"
                            else -> "A–Z"
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 4.dp, bottom = 2.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = if (selectedFilterChip == "Hi-Res") "Hi-Res Albums" else "All Albums",
                                    color = TextPrimary,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "${filteredAlbums.size}",
                                    color = TextMuted,
                                    fontSize = 12.sp
                                )
                            }

                            Row(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(Color(0x55181D24))
                                    .border(0.8.dp, GlassBorderSubtle, CircleShape)
                                    .clickable { sortMode = (sortMode + 1) % 3 }
                                    .padding(horizontal = 10.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.Sort,
                                    contentDescription = "Sort",
                                    tint = AmberGold,
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = sortLabel,
                                    color = TextSecondary,
                                    fontSize = 11.sp
                                )
                            }
                        }
                    }

                    // 2-Column Album Cards
                    items(filteredAlbums, key = { it.id }) { album ->
                        AlbumGridCard(
                            album = album,
                            onClick = { onAlbumClick(album) }
                        )
                    }
                }
            }
        }

        // Floating Mini-Player + iPhone Frosted Capsule Navigation Bar
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
        ) {
            AnimatedVisibility(visible = playbackState.currentTrack != null) {
                MiniPlayer(
                    playbackState = playbackState,
                    onTogglePlayPause = onTogglePlayPause,
                    onSkipNext = onSkipNext,
                    onClick = onMiniPlayerClick
                )
            }

            // Frosted iOS-style floating navigation bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp)
                    .clip(RoundedCornerShape(26.dp))
                    .background(Color(0xEB10141B), RoundedCornerShape(26.dp))
                    .border(
                        width = 0.8.dp,
                        brush = Brush.verticalGradient(
                            listOf(Color.White.copy(alpha = 0.18f), GlassBorderSubtle)
                        ),
                        shape = RoundedCornerShape(26.dp)
                    )
                    .padding(vertical = 6.dp, horizontal = 6.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                BottomNavItem(
                    icon = Icons.Filled.GridView,
                    label = "Library",
                    isSelected = true,
                    onClick = { onNavigateTab("Library") }
                )
                BottomNavItem(
                    icon = Icons.Filled.Folder,
                    label = "Folders",
                    isSelected = false,
                    onClick = { onNavigateTab("Folders") }
                )
                BottomNavItem(
                    icon = Icons.Filled.Search,
                    label = "Search",
                    isSelected = false,
                    onClick = { onNavigateTab("Search") }
                )
                BottomNavItem(
                    icon = Icons.Filled.Equalizer,
                    label = "Engine",
                    isSelected = false,
                    onClick = { onNavigateTab("Audio Engine") }
                )
                BottomNavItem(
                    icon = Icons.Filled.Settings,
                    label = "Settings",
                    isSelected = false,
                    onClick = { onNavigateTab("Audio Engine") }
                )
            }
        }
    }
}

@Composable
private fun InlineSearchTrackRow(
    track: Track,
    onClick: () -> Unit
) {
    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        onClick = onClick
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AlbumArtwork(
                albumId = track.albumId,
                contentDescription = track.album,
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFF1B2028))
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = track.title,
                    color = TextPrimary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${track.artist} • ${track.album}",
                    color = TextSecondary,
                    fontSize = 11.5.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(Color(0x33E5A95D))
                    .padding(horizontal = 6.dp, vertical = 2.dp)
            ) {
                Text(
                    text = track.formatBadge,
                    color = if (track.formatBadge == "WAV") IceBlue else AmberGold,
                    fontSize = 9.5.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun FolderCardItem(
    folder: FolderItem,
    onClick: () -> Unit
) {
    GlassCard(
        modifier = Modifier
            .width(190.dp)
            .height(98.dp),
        shape = RoundedCornerShape(20.dp),
        backgroundColor = GlassCardBackground,
        borderColor = GlassBorderColor,
        onClick = onClick
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Icon(
                    imageVector = Icons.Filled.Folder,
                    contentDescription = null,
                    tint = AmberGold,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = folder.folderName,
                    color = TextPrimary,
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = folder.folderPath,
                    color = TextMuted,
                    fontSize = 10.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "${folder.trackCount} tracks",
                    color = TextSecondary,
                    fontSize = 10.5.sp
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            val albumIdFromFolder = folder.artworkUri?.substringAfterLast("/")?.toLongOrNull()
            AlbumArtwork(
                albumId = albumIdFromFolder,
                contentDescription = folder.folderName,
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFF1B2028))
            )
        }
    }
}

@Composable
private fun AlbumGridCard(
    album: Album,
    onClick: () -> Unit
) {
    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        backgroundColor = GlassCardBackground,
        borderColor = GlassBorderColor,
        onClick = onClick
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .clip(RoundedCornerShape(15.dp))
                    .background(Color(0xFF191E25)),
                contentAlignment = Alignment.Center
            ) {
                AlbumArtwork(
                    albumId = album.id,
                    contentDescription = album.title,
                    modifier = Modifier.fillMaxSize()
                )

                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(8.dp)
                        .clip(RoundedCornerShape(7.dp))
                        .background(Color(0xCC07090C))
                        .border(0.6.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(7.dp))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = album.formatBadge,
                        color = if (album.formatBadge == "WAV") IceBlue else AmberGold,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = album.title,
                color = TextPrimary,
                fontSize = 13.5.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Text(
                text = album.artist,
                color = TextSecondary,
                fontSize = 11.5.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun BottomNavItem(
    icon: ImageVector,
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .background(if (isSelected) Color(0x22E5A95D) else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 5.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (isSelected) AmberGold else TextMuted,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            color = if (isSelected) AmberGold else TextMuted,
            fontSize = 10.sp,
            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
        )
    }
}
