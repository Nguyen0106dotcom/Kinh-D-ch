package com.example.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.LocalKinhDichRepository
import com.example.model.DivinationReading
import com.example.model.HexagramBookmark
import com.example.model.UiState
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class JournalViewModel(
    private val repository: LocalKinhDichRepository
) : ViewModel() {

    val readingsState: StateFlow<UiState<List<DivinationReading>>> =
        repository.observeReadings()
            .map<List<DivinationReading>, UiState<List<DivinationReading>>> { UiState.Success(it) }
            .catch { error ->
                if (error is CancellationException) throw error
                Log.w(TAG, "Error observing readings", error)
                emit(UiState.Error(error.localizedMessage ?: "Không thể tải nhật ký gieo quẻ"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Loading
            )

    val bookmarksState: StateFlow<UiState<List<HexagramBookmark>>> =
        repository.observeBookmarks()
            .map<List<HexagramBookmark>, UiState<List<HexagramBookmark>>> { UiState.Success(it) }
            .catch { error ->
                if (error is CancellationException) throw error
                Log.w(TAG, "Error observing bookmarks", error)
                emit(UiState.Error(error.localizedMessage ?: "Không thể tải danh sách quẻ đã lưu"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Loading
            )

    private val _actionMessage = MutableStateFlow<String?>(null)
    val actionMessage: StateFlow<String?> = _actionMessage.asStateFlow()

    fun clearActionMessage() {
        _actionMessage.update { null }
    }

    fun updateReading(readingId: String, question: String, notes: String) {
        viewModelScope.launch {
            val result = repository.updateReading(readingId, question, notes)
            result.fold(
                onSuccess = { _actionMessage.value = "Đã cập nhật ghi chú chiêm nghiệm" },
                onFailure = { err -> _actionMessage.value = err.localizedMessage ?: "Cập nhật thất bại" }
            )
        }
    }

    fun deleteReading(readingId: String) {
        viewModelScope.launch {
            val result = repository.deleteReading(readingId)
            result.fold(
                onSuccess = { _actionMessage.value = "Đã xóa quẻ khỏi nhật ký" },
                onFailure = { err -> _actionMessage.value = err.localizedMessage ?: "Xóa thất bại" }
            )
        }
    }

    fun toggleBookmark(hexagramNumber: Int, currentBookmarks: List<HexagramBookmark>) {
        val existing = currentBookmarks.firstOrNull { it.hexagramNumber.toInt() == hexagramNumber }
        viewModelScope.launch {
            val result = if (existing != null) {
                repository.removeBookmark(hexagramNumber)
            } else {
                repository.upsertBookmark(
                    hexagramNumber = hexagramNumber,
                    personalNote = ""
                )
            }
            result.fold(
                onSuccess = {
                    _actionMessage.value = if (existing != null) {
                        "Đã bỏ đánh dấu Quẻ #$hexagramNumber"
                    } else {
                        "Đã đánh dấu Quẻ #$hexagramNumber"
                    }
                },
                onFailure = { err ->
                    _actionMessage.value = err.localizedMessage ?: "Không thể cập nhật đánh dấu"
                }
            )
        }
    }

    fun saveBookmarkNote(
        hexagramNumber: Int,
        personalNote: String
    ) {
        viewModelScope.launch {
            val result = repository.upsertBookmark(
                hexagramNumber = hexagramNumber,
                personalNote = personalNote
            )
            result.fold(
                onSuccess = { _actionMessage.value = "Đã lưu ghi chú cho Quẻ #$hexagramNumber" },
                onFailure = { err ->
                    _actionMessage.value = err.localizedMessage ?: "Không thể lưu ghi chú"
                }
            )
        }
    }

    private companion object {
        const val TAG = "JournalVM"
        const val STOP_TIMEOUT_MILLIS = 5000L
    }
}
