package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.HexagramRepository
import com.example.model.CastingMethod
import com.example.model.DivinationReading
import com.example.model.HexagramBookmark
import com.example.model.LineType
import com.example.model.UiState
import com.example.ui.components.HexagramLinesDiagram
import com.example.ui.components.SealBadge
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun JournalScreen(
    readingsState: UiState<List<DivinationReading>>,
    bookmarksState: UiState<List<HexagramBookmark>>,
    onOpenHexagram: (Int, Set<Int>) -> Unit,
    onUpdateReading: (String, String, String) -> Unit,
    onDeleteReading: (String) -> Unit,
    onRemoveBookmark: (Int) -> Unit,
    onGoToDivination: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedSubTab by remember { mutableIntStateOf(0) }
    var editingReading by remember { mutableStateOf<DivinationReading?>(null) }

    val readingsCount = (readingsState as? UiState.Success)?.data?.size ?: 0
    val bookmarksCount = (bookmarksState as? UiState.Success)?.data?.size ?: 0

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 760.dp)
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column {
                Text(
                    text = "Nhật Ký Kinh Dịch",
                    style = MaterialTheme.typography.headlineLarge
                )
                Text(
                    text = "Lưu trữ trực tiếp trên thiết bị · $readingsCount quẻ đã gieo · $bookmarksCount quẻ đánh dấu",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                SegmentedButton(
                    selected = selectedSubTab == 0,
                    onClick = { selectedSubTab = 0 },
                    shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                    modifier = Modifier.testTag("journal_readings_tab")
                ) {
                    Text("Nhật Ký Quẻ")
                }
                SegmentedButton(
                    selected = selectedSubTab == 1,
                    onClick = { selectedSubTab = 1 },
                    shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                    modifier = Modifier.testTag("journal_bookmarks_tab")
                ) {
                    Text("Quẻ Đã Đánh Dấu")
                }
            }

            if (selectedSubTab == 0) {
                when (readingsState) {
                    is UiState.Loading -> {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator()
                        }
                    }

                    is UiState.Error -> {
                        Surface(
                            color = MaterialTheme.colorScheme.errorContainer,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = readingsState.message,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                modifier = Modifier.padding(16.dp)
                            )
                        }
                    }

                    is UiState.Success -> {
                        val readings = readingsState.data
                        if (readings.isEmpty()) {
                            EmptyJournalState(
                                onGoToDivination = onGoToDivination,
                                modifier = Modifier.weight(1f)
                            )
                        } else {
                            LazyColumn(
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                                contentPadding = PaddingValues(bottom = 20.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                items(readings, key = { it.id }) { reading ->
                                    SavedReadingCard(
                                        reading = reading,
                                        onOpenPrimary = {
                                            onOpenHexagram(
                                                reading.primaryHexagramNumber.toInt(),
                                                reading.movingLineIndices.map { it.toInt() }.toSet()
                                            )
                                        },
                                        onOpenTransformed = {
                                            onOpenHexagram(reading.transformedHexagramNumber.toInt(), emptySet())
                                        },
                                        onEdit = { editingReading = reading },
                                        onDelete = { onDeleteReading(reading.id) }
                                    )
                                }
                            }
                        }
                    }
                }
            } else {
                when (bookmarksState) {
                    is UiState.Loading -> {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator()
                        }
                    }

                    is UiState.Error -> {
                        Surface(
                            color = MaterialTheme.colorScheme.errorContainer,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = bookmarksState.message,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                modifier = Modifier.padding(16.dp)
                            )
                        }
                    }

                    is UiState.Success -> {
                        val bookmarks = bookmarksState.data
                        if (bookmarks.isEmpty()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(
                                        imageVector = Icons.Filled.Bookmark,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                                        modifier = Modifier.size(48.dp)
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = "Chưa có quẻ nào được đánh dấu.",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = "Nhấn biểu tượng đánh dấu ở thư viện 64 Quẻ để lưu tâm đắc.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        } else {
                            LazyColumn(
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                                contentPadding = PaddingValues(bottom = 20.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                items(bookmarks, key = { it.id }) { bookmark ->
                                    val hex = HexagramRepository.getByNumber(bookmark.hexagramNumber.toInt())
                                    Card(
                                        shape = RoundedCornerShape(18.dp),
                                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { onOpenHexagram(hex.number, emptySet()) }
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(16.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                                        ) {
                                            HexagramLinesDiagram(
                                                linesFromBottom = hex.lines,
                                                lineWidth = 48.dp,
                                                lineHeight = 5.dp,
                                                lineSpacing = 4.dp
                                            )
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = "#${hex.number} · ${hex.hanViet} (${hex.hanNom})",
                                                    style = MaterialTheme.typography.titleMedium,
                                                    fontWeight = FontWeight.Bold
                                                )
                                                Text(
                                                    text = if (bookmark.personalNote.isNotBlank()) bookmark.personalNote else hex.judgement,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    maxLines = 2,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                            IconButton(
                                                onClick = { onRemoveBookmark(hex.number) },
                                                modifier = Modifier.size(48.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Filled.Delete,
                                                    contentDescription = "Xóa đánh dấu",
                                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    editingReading?.let { target ->
        EditReadingDialog(
            reading = target,
            onDismiss = { editingReading = null },
            onConfirm = { updatedQuestion, updatedNotes ->
                onUpdateReading(target.id, updatedQuestion, updatedNotes)
                editingReading = null
            }
        )
    }
}

@Composable
private fun EmptyJournalState(
    onGoToDivination: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_empty_journal_1796917042346),
            contentDescription = "Ba đồng xu cổ và cuộn giấy Kinh Dịch",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 320.dp)
                .height(190.dp)
                .clip(RoundedCornerShape(20.dp))
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "Nhật Ký Gieo Quẻ Trống",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.SemiBold
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "Khi bạn gieo quẻ Lục Hào hoặc Mai Hoa và lưu lại, hành trình chiêm nghiệm sẽ hiện hữu tại đây.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(16.dp))
        Button(
            onClick = onGoToDivination,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .height(48.dp)
                .testTag("empty_journal_cast_button")
        ) {
            Text("Gieo Quẻ Đầu Tiên")
        }
    }
}

@Composable
private fun SavedReadingCard(
    reading: DivinationReading,
    onOpenPrimary: () -> Unit,
    onOpenTransformed: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val primaryHex = remember(reading.primaryHexagramNumber) {
        HexagramRepository.getByNumber(reading.primaryHexagramNumber.toInt())
    }
    val transformedHex = remember(reading.transformedHexagramNumber) {
        HexagramRepository.getByNumber(reading.transformedHexagramNumber.toInt())
    }
    val methodLabel = remember(reading.method) { CastingMethod.fromRaw(reading.method).label }
    val lineBools = remember(reading.lines) {
        val raw = if (reading.lines.size == 6) reading.lines else listOf(7L, 7L, 7L, 7L, 7L, 7L)
        raw.map { LineType.fromNumeric(it.toInt()).isYang }
    }
    val movingSet = remember(reading.movingLineIndices) {
        reading.movingLineIndices.map { it.toInt() }.toSet()
    }
    val dateLabel = remember(reading.createdAtMillis, reading.updatedAtMillis) {
        val millis = reading.updatedAtMillis.takeIf { it > 0L }
            ?: reading.createdAtMillis.takeIf { it > 0L }
            ?: System.currentTimeMillis()
        SimpleDateFormat("dd/MM/yyyy · HH:mm", Locale.getDefault()).format(Date(millis))
    }

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onOpenPrimary)
            .testTag("saved_reading_card_${reading.id}")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                SealBadge(text = methodLabel)
                Text(
                    text = dateLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Text(
                text = reading.question,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                HexagramLinesDiagram(
                    linesFromBottom = lineBools,
                    movingIndices = movingSet,
                    lineWidth = 52.dp,
                    lineHeight = 5.dp,
                    lineSpacing = 4.dp
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Quẻ Chủ: #${primaryHex.number} ${primaryHex.hanViet}",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                    if (transformedHex.number != primaryHex.number) {
                        Text(
                            text = "Quẻ Biến: #${transformedHex.number} ${transformedHex.hanViet}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.clickable(onClick = onOpenTransformed)
                        )
                    } else {
                        Text(
                            text = "Quẻ tĩnh · Không biến quẻ",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    if (reading.notes.isNotBlank()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = reading.notes,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(
                    onClick = onEdit,
                    modifier = Modifier.testTag("edit_reading_${reading.id}")
                ) {
                    Icon(Icons.Filled.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Sửa ghi chú")
                }
                TextButton(
                    onClick = onDelete,
                    modifier = Modifier.testTag("delete_reading_${reading.id}")
                ) {
                    Icon(
                        Icons.Filled.Delete,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Xóa", color = MaterialTheme.colorScheme.error)
                }
            }
        }
    }
}

@Composable
private fun EditReadingDialog(
    reading: DivinationReading,
    onDismiss: () -> Unit,
    onConfirm: (String, String) -> Unit
) {
    var questionDraft by remember(reading.id) { mutableStateOf(reading.question) }
    var notesDraft by remember(reading.id) { mutableStateOf(reading.notes) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Cập Nhật Chiêm Nghiệm") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = questionDraft,
                    onValueChange = { if (it.length <= 300) questionDraft = it },
                    label = { Text("Câu hỏi") },
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = notesDraft,
                    onValueChange = { if (it.length <= 2000) notesDraft = it },
                    label = { Text("Ghi chú & Ứng nghiệm") },
                    maxLines = 5,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(onClick = { onConfirm(questionDraft, notesDraft) }) {
                Text("Lưu")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Hủy")
            }
        }
    )
}
