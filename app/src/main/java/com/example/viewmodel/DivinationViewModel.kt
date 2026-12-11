package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.CastComputationResult
import com.example.data.HexagramRepository
import com.example.data.local.LocalKinhDichRepository
import com.example.model.CastingMethod
import com.example.model.LineType
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class DivinationTab {
    COINS,
    MEI_HUA
}

data class DivinationUiState(
    val activeTab: DivinationTab = DivinationTab.COINS,
    val question: String = "",
    val tossedLines: List<LineType> = emptyList(),
    val lastCoins: List<Boolean> = listOf(true, false, true),
    val isTossing: Boolean = false,
    val meiHuaFirstNumber: String = "",
    val meiHuaSecondNumber: String = "",
    val result: CastComputationResult? = null,
    val personalNote: String = "",
    val isSaving: Boolean = false,
    val savedReadingId: String? = null,
    val statusMessage: String? = null
)

class DivinationViewModel(
    private val repository: LocalKinhDichRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(DivinationUiState())
    val uiState: StateFlow<DivinationUiState> = _uiState.asStateFlow()

    fun selectTab(tab: DivinationTab) {
        _uiState.update { it.copy(activeTab = tab, statusMessage = null) }
    }

    fun updateQuestion(value: String) {
        if (value.length <= 300) {
            _uiState.update { it.copy(question = value) }
        }
    }

    fun updatePersonalNote(value: String) {
        if (value.length <= 2000) {
            _uiState.update { it.copy(personalNote = value) }
        }
    }

    fun updateMeiHuaFirst(value: String) {
        val filtered = value.filter { it.isDigit() }.take(4)
        _uiState.update { it.copy(meiHuaFirstNumber = filtered) }
    }

    fun updateMeiHuaSecond(value: String) {
        val filtered = value.filter { it.isDigit() }.take(4)
        _uiState.update { it.copy(meiHuaSecondNumber = filtered) }
    }

    fun tossNextCoin() {
        val current = _uiState.value
        if (current.isTossing || current.tossedLines.size >= 6) return

        viewModelScope.launch {
            _uiState.update { it.copy(isTossing = true, statusMessage = null) }
            delay(360)
            val (coins, lineType) = HexagramRepository.tossThreeCoins()
            val updatedLines = _uiState.value.tossedLines + lineType
            val computed = if (updatedLines.size == 6) {
                HexagramRepository.computeFromLines(
                    lines = updatedLines,
                    method = CastingMethod.THREE_COINS,
                    summaryNote = "Gieo 3 đồng xu Lục Hào (${updatedLines.count { it.isMoving }} hào động)"
                )
            } else {
                null
            }
            _uiState.update {
                it.copy(
                    isTossing = false,
                    lastCoins = coins,
                    tossedLines = updatedLines,
                    result = computed,
                    savedReadingId = null
                )
            }
        }
    }

    fun quickCastAllCoins() {
        if (_uiState.value.isTossing) return
        viewModelScope.launch {
            _uiState.update { it.copy(isTossing = true, statusMessage = null) }
            delay(300)
            val pairs = List(6) { HexagramRepository.tossThreeCoins() }
            val lines = pairs.map { it.second }
            val lastCoins = pairs.last().first
            val computed = HexagramRepository.computeFromLines(
                lines = lines,
                method = CastingMethod.QUICK_CAST,
                summaryNote = "Gieo nhanh Lục Hào (${lines.count { it.isMoving }} hào động)"
            )
            _uiState.update {
                it.copy(
                    isTossing = false,
                    lastCoins = lastCoins,
                    tossedLines = lines,
                    result = computed,
                    savedReadingId = null
                )
            }
        }
    }

    fun castMeiHuaCurrentTime() {
        val computed = HexagramRepository.castMeiHuaByCurrentTime()
        _uiState.update {
            it.copy(
                result = computed,
                tossedLines = computed.lines,
                savedReadingId = null,
                statusMessage = null
            )
        }
    }

    fun castMeiHuaNumbers() {
        val n1 = _uiState.value.meiHuaFirstNumber.toIntOrNull()
        val n2 = _uiState.value.meiHuaSecondNumber.toIntOrNull()
        if (n1 == null || n2 == null || n1 <= 0 || n2 <= 0) {
            _uiState.update {
                it.copy(statusMessage = "Vui lòng nhập hai số nguyên dương để lập quẻ Mai Hoa.")
            }
            return
        }
        val computed = HexagramRepository.castMeiHuaByNumbers(n1, n2)
        _uiState.update {
            it.copy(
                result = computed,
                tossedLines = computed.lines,
                savedReadingId = null,
                statusMessage = null
            )
        }
    }

    fun resetCast() {
        _uiState.update {
            DivinationUiState(activeTab = it.activeTab, question = it.question)
        }
    }

    fun clearStatusMessage() {
        _uiState.update { it.copy(statusMessage = null) }
    }

    fun saveCurrentReading() {
        val state = _uiState.value
        val result = state.result ?: return
        if (state.isSaving || state.savedReadingId != null) return

        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, statusMessage = null) }
            val saveResult = repository.saveReading(
                question = state.question,
                method = result.method,
                primaryHexagramNumber = result.primaryHexagram.number,
                transformedHexagramNumber = result.transformedHexagram.number,
                mutualHexagramNumber = result.mutualHexagram.number,
                lines = result.lines.map { it.numericValue },
                movingLineIndices = result.movingLineIndices,
                notes = state.personalNote.ifBlank { result.summaryNote }
            )
            saveResult.fold(
                onSuccess = { docId ->
                    _uiState.update {
                        it.copy(
                            isSaving = false,
                            savedReadingId = docId,
                            statusMessage = "Đã lưu quẻ vào Nhật ký Kinh Dịch"
                        )
                    }
                },
                onFailure = { error ->
                    _uiState.update {
                        it.copy(
                            isSaving = false,
                            statusMessage = error.localizedMessage ?: "Không thể lưu quẻ lúc này."
                        )
                    }
                }
            )
        }
    }
}
