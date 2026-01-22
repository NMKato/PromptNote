package de.codequadrat.promptnote.ui.screens.completed.components

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import de.codequadrat.promptnote.data.repository.NoteRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class CompletedNotesViewModel(
    private val repository: NoteRepository
) : ViewModel() {

    val completedNotes = repository.getCompletedNotes()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000),emptyList())

    private val _selected = MutableStateFlow<Set<Long>>(emptySet())
    val selected: StateFlow<Set<Long>> = _selected

    fun toggleSelection(id: Long) {
        _selected.update { s -> if (id in s) s - id else s + id }
    }

    fun clearSelection() = _selected.update { emptySet() }

    fun selectAll(ids: List<Long>) = _selected.update { ids.toSet() }

    fun deleteSelected() = viewModelScope.launch {
        val ids = selected.value.toList()
        if (ids.isNotEmpty()) repository.deleteByIds(ids)
        clearSelection()
    }

    fun deleteAllCompleted() = viewModelScope.launch {
        repository.deleteAllCompleted()
        clearSelection()
    }

    companion object {
        fun provideFactory(repository: NoteRepository) = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return CompletedNotesViewModel(repository) as T
            }
        }
    }
}