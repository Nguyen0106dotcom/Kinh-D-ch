package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BookmarkAdded
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.Numbers
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.CastComputationResult
import com.example.model.Hexagram
import com.example.ui.components.AntiqueCoinsRow
import com.example.ui.components.HexagramLinesDiagram
import com.example.ui.components.InteractiveCastingHexagramBoard
import com.example.ui.components.SealBadge
import com.example.viewmodel.DivinationTab
import com.example.viewmodel.DivinationViewModel

@Composable
fun DivinationScreen(
    viewModel: DivinationViewModel,
    onOpenHexagram: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 680.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Top editorial banner
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                modifier = Modifier.fillMaxWidth()
            ) {
                Box {
                    Image(
                        painter = painterResource(id = R.drawable.img_hero_kinhdich_1796917042394),
                        contentDescription = "Phong cảnh sơn thủy Kinh Dịch",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(112.dp)
                    )
                    Surface(
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.86f),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(12.dp)
                    ) {
                        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                            Text(
                                text = "Chiêm Bốc Kinh Dịch",
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Tĩnh tâm đặt câu hỏi trước khi lập quẻ",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // Method selector
            SingleChoiceSegmentedButtonRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("divination_method_selector")
            ) {
                SegmentedButton(
                    selected = state.activeTab == DivinationTab.COINS,
                    onClick = { viewModel.selectTab(DivinationTab.COINS) },
                    shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                    modifier = Modifier.testTag("tab_three_coins")
                ) {
                    Text("Tung 3 Đồng Xu")
                }
                SegmentedButton(
                    selected = state.activeTab == DivinationTab.MEI_HUA,
                    onClick = { viewModel.selectTab(DivinationTab.MEI_HUA) },
                    shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                    modifier = Modifier.testTag("tab_mei_hua")
                ) {
                    Text("Mai Hoa Dịch Số")
                }
            }

            // Question Input
            OutlinedTextField(
                value = state.question,
                onValueChange = viewModel::updateQuestion,
                label = { Text("Câu hỏi / Tâm niệm của bạn") },
                placeholder = { Text("Ví dụ: Dự án sắp tới có thuận lợi không?") },
                singleLine = false,
                maxLines = 3,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("question_input")
            )

            // Casting Board
            if (state.activeTab == DivinationTab.COINS) {
                CoinCastingSection(
                    state = state,
                    onTossNext = viewModel::tossNextCoin,
                    onQuickCast = viewModel::quickCastAllCoins,
                    onReset = viewModel::resetCast
                )
            } else {
                MeiHuaCastingSection(
                    firstNum = state.meiHuaFirstNumber,
                    secondNum = state.meiHuaSecondNumber,
                    onFirstChange = viewModel::updateMeiHuaFirst,
                    onSecondChange = viewModel::updateMeiHuaSecond,
                    onCastTime = viewModel::castMeiHuaCurrentTime,
                    onCastNumbers = viewModel::castMeiHuaNumbers,
                    onReset = viewModel::resetCast
                )
            }

            if (state.statusMessage != null) {
                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = state.statusMessage ?: "",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            // Result Presentation
            AnimatedVisibility(visible = state.result != null) {
                state.result?.let { result ->
                    CastResultCard(
                        result = result,
                        personalNote = state.personalNote,
                        onPersonalNoteChange = viewModel::updatePersonalNote,
                        isSaving = state.isSaving,
                        isSaved = state.savedReadingId != null,
                        onSave = viewModel::saveCurrentReading,
                        onOpenHexagram = onOpenHexagram
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun CoinCastingSection(
    state: com.example.viewmodel.DivinationUiState,
    onTossNext: () -> Unit,
    onQuickCast: () -> Unit,
    onReset: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Lập Quẻ Lục Hào (${state.tossedLines.size}/6)",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                if (state.tossedLines.isNotEmpty()) {
                    OutlinedButton(
                        onClick = onReset,
                        modifier = Modifier.testTag("reset_cast_button")
                    ) {
                        Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Gieo lại")
                    }
                }
            }

            AntiqueCoinsRow(
                coins = state.lastCoins,
                isTossing = state.isTossing
            )

            InteractiveCastingHexagramBoard(
                tossedLines = state.tossedLines,
                modifier = Modifier.fillMaxWidth()
            )

            if (state.tossedLines.size < 6) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = onTossNext,
                        enabled = !state.isTossing,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .testTag("toss_coin_button")
                    ) {
                        Icon(Icons.Filled.Casino, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Tung Hào ${state.tossedLines.size + 1}")
                    }
                    FilledTonalButton(
                        onClick = onQuickCast,
                        enabled = !state.isTossing,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .height(50.dp)
                            .testTag("quick_cast_button")
                    ) {
                        Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Gieo nhanh")
                    }
                }
            }
        }
    }
}

@Composable
private fun MeiHuaCastingSection(
    firstNum: String,
    secondNum: String,
    onFirstChange: (String) -> Unit,
    onSecondChange: (String) -> Unit,
    onCastTime: () -> Unit,
    onCastNumbers: () -> Unit,
    onReset: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = "Mai Hoa Dịch Số",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = "Lấy số theo thời khắc hiện tại (Năm, Tháng, Ngày, Giờ Địa Chi) hoặc nhập hai số tự nhiên ngẫu nhiên hiện lên trong tâm.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Button(
                onClick = onCastTime,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("cast_meihua_time_button")
            ) {
                Icon(Icons.Filled.AccessTime, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Lập Quẻ Theo Giờ Hiện Tại")
            }

            HorizontalDivider()

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = firstNum,
                    onValueChange = onFirstChange,
                    label = { Text("Số thứ nhất (Thượng)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("meihua_num1_input")
                )
                OutlinedTextField(
                    value = secondNum,
                    onValueChange = onSecondChange,
                    label = { Text("Số thứ hai (Hạ)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("meihua_num2_input")
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                FilledTonalButton(
                    onClick = onCastNumbers,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("cast_meihua_numbers_button")
                ) {
                    Icon(Icons.Filled.Numbers, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Lập Quẻ Theo 2 Số")
                }
                OutlinedButton(
                    onClick = onReset,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.height(48.dp)
                ) {
                    Text("Xóa")
                }
            }
        }
    }
}

@Composable
private fun CastResultCard(
    result: CastComputationResult,
    personalNote: String,
    onPersonalNoteChange: (String) -> Unit,
    isSaving: Boolean,
    isSaved: Boolean,
    onSave: () -> Unit,
    onOpenHexagram: (Int) -> Unit
) {
    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                SealBadge(text = result.method.label)
                if (result.movingLineIndices.isNotEmpty()) {
                    Text(
                        text = "Động hào ${result.movingLineIndices.joinToString(", ")}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold
                    )
                } else {
                    Text(
                        text = "Quẻ tĩnh (Không động hào)",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
            }

            if (result.summaryNote.isNotBlank()) {
                Text(
                    text = result.summaryNote,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Tri-Hexagram Row: Quẻ Chủ -> Quẻ Hỗ -> Quẻ Biến
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MiniHexagramTile(
                    roleLabel = "Quẻ Chủ",
                    hexagram = result.primaryHexagram,
                    movingIndices = result.movingLineIndices.toSet(),
                    onClick = { onOpenHexagram(result.primaryHexagram.number) },
                    modifier = Modifier.weight(1f)
                )
                MiniHexagramTile(
                    roleLabel = "Quẻ Hỗ",
                    hexagram = result.mutualHexagram,
                    movingIndices = emptySet(),
                    onClick = { onOpenHexagram(result.mutualHexagram.number) },
                    modifier = Modifier.weight(1f)
                )
                MiniHexagramTile(
                    roleLabel = "Quẻ Biến",
                    hexagram = result.transformedHexagram,
                    movingIndices = emptySet(),
                    onClick = { onOpenHexagram(result.transformedHexagram.number) },
                    modifier = Modifier.weight(1f)
                )
            }

            // Primary Hexagram interpretation preview
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "#${result.primaryHexagram.number} · ${result.primaryHexagram.hanViet} (${result.primaryHexagram.hanNom})",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = result.primaryHexagram.judgement,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        text = result.primaryHexagram.overview,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (result.movingLineIndices.isNotEmpty()) {
                        HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                        Text(
                            text = "Lời Hào Động cần lưu tâm:",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                        result.movingLineIndices.forEach { haoIndex ->
                            val lineText = result.primaryHexagram.lineMeanings.getOrNull(haoIndex - 1)
                            if (lineText != null) {
                                Text(
                                    text = "• $lineText",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }

            OutlinedTextField(
                value = personalNote,
                onValueChange = onPersonalNoteChange,
                label = { Text("Ghi chú chiêm nghiệm cá nhân (tùy chọn)") },
                placeholder = { Text("Ghi lại cảm nhận hoặc hoàn cảnh lúc gieo quẻ...") },
                maxLines = 3,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("reading_note_input")
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onSave,
                    enabled = !isSaving && !isSaved,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isSaved) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("save_reading_button")
                ) {
                    if (isSaving) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            color = MaterialTheme.colorScheme.onPrimary,
                            strokeWidth = 2.dp
                        )
                    } else {
                        Icon(
                            imageVector = if (isSaved) Icons.Filled.BookmarkAdded else Icons.Filled.BookmarkAdd,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (isSaved) "Đã lưu vào Nhật ký" else "Lưu vào Nhật ký")
                    }
                }

                OutlinedButton(
                    onClick = { onOpenHexagram(result.primaryHexagram.number) },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("view_full_hexagram_button")
                ) {
                    Text("Chi tiết")
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun MiniHexagramTile(
    roleLabel: String,
    hexagram: Hexagram,
    movingIndices: Set<Int>,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
        modifier = modifier
            .clickable(onClick = onClick)
            .testTag("mini_hexagram_${hexagram.number}")
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = roleLabel,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            HexagramLinesDiagram(
                linesFromBottom = hexagram.lines,
                movingIndices = movingIndices,
                lineWidth = 44.dp,
                lineHeight = 4.dp,
                lineSpacing = 3.dp
            )
            Text(
                text = "#${hexagram.number} ${hexagram.hanViet}",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center,
                maxLines = 2
            )
        }
    }
}
