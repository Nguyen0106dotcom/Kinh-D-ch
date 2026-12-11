package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.HexagramRepository
import com.example.model.Trigram
import com.example.model.WuXing
import com.example.ui.components.BaguaInteractiveWheel
import com.example.ui.components.HexagramLinesDiagram
import com.example.ui.components.SealBadge

@Composable
fun BaguaLearnScreen(
    onOpenHexagram: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    var useHouTian by remember { mutableStateOf(false) }
    var selectedTrigram by remember { mutableStateOf(Trigram.CAN) }

    // Order clockwise starting from Top (12 o'clock)
    val xianTianClockOrder = remember {
        listOf(
            Trigram.CAN,          // Top (South)
            Trigram.TON,          // Top-Right (SW)
            Trigram.KHAM,         // Right (West)
            Trigram.CAN_MOUNTAIN, // Bottom-Right (NW)
            Trigram.KHON,         // Bottom (North)
            Trigram.CHAN,         // Bottom-Left (NE)
            Trigram.LY,           // Left (East)
            Trigram.DOAI          // Top-Left (SE)
        )
    }

    val houTianClockOrder = remember {
        listOf(
            Trigram.LY,           // Top (South)
            Trigram.KHON,         // Top-Right (SW)
            Trigram.DOAI,         // Right (West)
            Trigram.CAN,          // Bottom-Right (NW)
            Trigram.KHAM,         // Bottom (North)
            Trigram.CAN_MOUNTAIN, // Bottom-Left (NE)
            Trigram.CHAN,         // Left (East)
            Trigram.TON           // Top-Left (SE)
        )
    }

    val pureHexagram = remember(selectedTrigram) {
        HexagramRepository.findByTrigrams(selectedTrigram, selectedTrigram)
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 700.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Bát Quái & Dịch Lý",
                style = MaterialTheme.typography.headlineLarge
            )
            Text(
                text = "Chạm vào từng quẻ đơn trên đồ hình để khám phá Ngũ Hành, Phương vị và Thuần quái tương ứng.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                SegmentedButton(
                    selected = !useHouTian,
                    onClick = { useHouTian = false },
                    shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                    modifier = Modifier.testTag("bagua_xiantian_tab")
                ) {
                    Text("Tiên Thiên Bát Quái")
                }
                SegmentedButton(
                    selected = useHouTian,
                    onClick = { useHouTian = true },
                    shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                    modifier = Modifier.testTag("bagua_houtian_tab")
                ) {
                    Text("Hậu Thiên Bát Quái")
                }
            }

            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    BaguaInteractiveWheel(
                        trigramsInOrder = if (useHouTian) houTianClockOrder else xianTianClockOrder,
                        selectedTrigram = selectedTrigram,
                        onSelectTrigram = { selectedTrigram = it },
                        modifier = Modifier.widthIn(max = 360.dp)
                    )
                    Text(
                        text = if (useHouTian) "Đồ hình Hậu Thiên (Văn Vương · Ứng dụng phong thủy & biến hóa)"
                        else "Đồ hình Tiên Thiên (Phục Hy · Thể nguyên lý Âm Dương đối đãi)",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Selected Trigram details
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "${selectedTrigram.symbol} Quẻ ${selectedTrigram.vietnameseName} (${selectedTrigram.hanNom})",
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Số Tiên Thiên: ${selectedTrigram.xianTianNumber} · Hành ${selectedTrigram.wuXing.vietnamese}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        SealBadge(text = selectedTrigram.natureSymbol)
                    }

                    Text(
                        text = selectedTrigram.description,
                        style = MaterialTheme.typography.bodyMedium
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        InfoPill(
                            label = "Đức tính",
                            value = selectedTrigram.attribute,
                            modifier = Modifier.weight(1f)
                        )
                        InfoPill(
                            label = "Gia đình",
                            value = selectedTrigram.familyRole,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        InfoPill(
                            label = "Phương vị Tiên Thiên",
                            value = selectedTrigram.xianTianDirection,
                            modifier = Modifier.weight(1f)
                        )
                        InfoPill(
                            label = "Phương vị Hậu Thiên",
                            value = selectedTrigram.houTianDirection,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    HorizontalDivider()

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            HexagramLinesDiagram(
                                linesFromBottom = pureHexagram.lines,
                                lineWidth = 42.dp,
                                lineHeight = 4.dp,
                                lineSpacing = 3.dp
                            )
                            Column {
                                Text(
                                    text = "Quẻ kép: #${pureHexagram.number} ${pureHexagram.hanViet}",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = pureHexagram.judgement,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        OutlinedButton(
                            onClick = { onOpenHexagram(pureHexagram.number) },
                            modifier = Modifier.testTag("open_pure_hexagram_button")
                        ) {
                            Text("Xem")
                        }
                    }
                }
            }

            // Ngũ Hành & Nguyên lý Kinh Dịch reference
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Ngũ Hành Sinh Khắc & Dịch Lý Cốt Lõi",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "• Tương sinh: Kim sinh Thủy → Thủy sinh Mộc → Mộc sinh Hỏa → Hỏa sinh Thổ → Thổ sinh Kim.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Text(
                        text = "• Tương khắc: Kim khắc Mộc → Mộc khắc Thổ → Thổ khắc Thủy → Thủy khắc Hỏa → Hỏa khắc Kim.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    HorizontalDivider()
                    WuXing.entries.forEach { element ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Hành ${element.vietnamese}",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = element.nature,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun InfoPill(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surface,
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = value,
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}
