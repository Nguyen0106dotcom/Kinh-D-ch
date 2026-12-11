package com.example.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.HexagramRepository
import com.example.model.Hexagram
import com.example.model.HexagramBookmark
import com.example.model.Trigram
import com.example.ui.components.HexagramLinesDiagram
import com.example.ui.components.SealBadge

@Composable
fun HexagramsLibraryScreen(
    bookmarks: List<HexagramBookmark>,
    onToggleBookmark: (Int) -> Unit,
    onOpenHexagram: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedTrigram by remember { mutableStateOf<Trigram?>(null) }
    var onlyBookmarked by remember { mutableStateOf(false) }

    val bookmarkedNumbers by remember(bookmarks) {
        derivedStateOf { bookmarks.map { it.hexagramNumber.toInt() }.toSet() }
    }

    val filteredHexagrams by remember(searchQuery, selectedTrigram, onlyBookmarked, bookmarkedNumbers) {
        derivedStateOf {
            val q = searchQuery.trim().lowercase()
            HexagramRepository.allHexagrams.filter { hex ->
                val matchesSearch = q.isEmpty() ||
                    hex.number.toString() == q ||
                    hex.hanViet.lowercase().contains(q) ||
                    hex.vietnameseTitle.lowercase().contains(q) ||
                    hex.overview.lowercase().contains(q)
                val matchesTrigram = selectedTrigram == null ||
                    hex.upperTrigram == selectedTrigram ||
                    hex.lowerTrigram == selectedTrigram
                val matchesBookmark = !onlyBookmarked || hex.number in bookmarkedNumbers
                matchesSearch && matchesTrigram && matchesBookmark
            }
        }
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 880.dp)
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            Text(
                text = "64 Quẻ Kinh Dịch",
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = "Tra cứu Thoán từ, Đại Tượng và lời giải sáu hào Chu Dịch",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Tìm theo số (1-64), tên quẻ, từ khóa...") },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(Icons.Filled.Clear, contentDescription = "Xóa tìm kiếm")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("hexagram_search_input")
            )

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = onlyBookmarked,
                    onClick = { onlyBookmarked = !onlyBookmarked },
                    label = { Text("Đã lưu (${bookmarkedNumbers.size})") },
                    leadingIcon = {
                        Icon(
                            imageVector = if (onlyBookmarked) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    },
                    modifier = Modifier.testTag("filter_bookmarked_chip")
                )
                FilterChip(
                    selected = selectedTrigram == null,
                    onClick = { selectedTrigram = null },
                    label = { Text("Tất cả") }
                )
                Trigram.entries.forEach { trigram ->
                    FilterChip(
                        selected = selectedTrigram == trigram,
                        onClick = {
                            selectedTrigram = if (selectedTrigram == trigram) null else trigram
                        },
                        label = { Text("${trigram.symbol} ${trigram.vietnameseName}") },
                        modifier = Modifier.testTag("filter_trigram_${trigram.name.lowercase()}")
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            if (filteredHexagrams.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Không tìm thấy quẻ phù hợp với bộ lọc hiện tại.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 164.dp),
                    contentPadding = PaddingValues(bottom = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    items(filteredHexagrams, key = { it.number }) { hexagram ->
                        HexagramGridCard(
                            hexagram = hexagram,
                            isBookmarked = hexagram.number in bookmarkedNumbers,
                            onToggleBookmark = { onToggleBookmark(hexagram.number) },
                            onClick = { onOpenHexagram(hexagram.number) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HexagramGridCard(
    hexagram: Hexagram,
    isBookmarked: Boolean,
    onToggleBookmark: () -> Unit,
    onClick: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("hexagram_card_${hexagram.number}")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                SealBadge(text = "Quẻ ${hexagram.number}")
                IconButton(
                    onClick = onToggleBookmark,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("bookmark_hexagram_${hexagram.number}")
                ) {
                    Icon(
                        imageVector = if (isBookmarked) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                        contentDescription = if (isBookmarked) "Bỏ đánh dấu quẻ ${hexagram.hanViet}" else "Đánh dấu quẻ ${hexagram.hanViet}",
                        tint = if (isBookmarked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    HexagramLinesDiagram(
                        linesFromBottom = hexagram.lines,
                        lineWidth = 54.dp,
                        lineHeight = 5.dp,
                        lineSpacing = 4.dp
                    )
                    Text(
                        text = hexagram.hanNom,
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            Column {
                Text(
                    text = hexagram.hanViet,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = hexagram.elementPairLabel,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
