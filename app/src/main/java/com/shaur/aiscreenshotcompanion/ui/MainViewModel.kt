package com.shaur.aiscreenshotcompanion.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.shaur.aiscreenshotcompanion.data.local.entity.ScreenshotEntity
import com.shaur.aiscreenshotcompanion.data.repository.ScreenshotRepository
import com.shaur.aiscreenshotcompanion.data.worker.OcrWorker
import com.shaur.aiscreenshotcompanion.util.PermissionUtils
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Calendar

enum class FilterOption { ALL, TODAY, THIS_WEEK, FAVORITES }
enum class SortOption { NEWEST, OLDEST }

@OptIn(ExperimentalCoroutinesApi::class)
class MainViewModel(application: Application) : AndroidViewModel(application) {
    val repository = ScreenshotRepository(application)

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedFilter = MutableStateFlow(FilterOption.ALL)
    val selectedFilter: StateFlow<FilterOption> = _selectedFilter.asStateFlow()

    private val _sortOption = MutableStateFlow(SortOption.NEWEST)
    val sortOption: StateFlow<SortOption> = _sortOption.asStateFlow()

    private val _selectedScreenshotId = MutableStateFlow<Long?>(null)
    val selectedScreenshotId: StateFlow<Long?> = _selectedScreenshotId.asStateFlow()

    private val _selectionMode = MutableStateFlow(false)
    val selectionMode: StateFlow<Boolean> = _selectionMode.asStateFlow()

    private val _selectedIds = MutableStateFlow<Set<Long>>(emptySet())
    val selectedIds: StateFlow<Set<Long>> = _selectedIds.asStateFlow()

    val isLibraryLoaded: StateFlow<Boolean> = repository.allScreenshotsFlow
        .map { true }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), false)

    val allScreenshots: StateFlow<List<ScreenshotEntity>> = repository.allScreenshotsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val screenshots: StateFlow<List<ScreenshotEntity>> = combine(
        _searchQuery,
        _selectedFilter,
        _sortOption
    ) { query, filter, sort -> Triple(query, filter, sort) }
        .flatMapLatest { (query, filter, sort) ->
            val baseFlow = if (query.isBlank()) repository.allScreenshotsFlow else repository.searchScreenshots(query)
            baseFlow.map { list ->
                val filtered = when (filter) {
                    FilterOption.ALL -> list
                    FilterOption.TODAY -> list.filter { it.dateAdded >= getStartOfTodaySeconds() }
                    FilterOption.THIS_WEEK -> list.filter { it.dateAdded >= getStartOfWeekSeconds() }
                    FilterOption.FAVORITES -> list.filter { it.isFavorite }
                }
                when (sort) {
                    SortOption.NEWEST -> filtered.sortedByDescending { it.dateAdded }
                    SortOption.OLDEST -> filtered.sortedBy { it.dateAdded }
                }
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val selectedScreenshot: StateFlow<ScreenshotEntity?> = combine(
        repository.allScreenshotsFlow,
        _selectedScreenshotId
    ) { list, id -> if (id == null) null else list.find { it.mediaStoreId == id } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    fun onSearchQueryChanged(query: String) { _searchQuery.value = query }
    fun clearSearchQuery() { _searchQuery.value = "" }
    fun selectScreenshot(id: Long) { _selectedScreenshotId.value = id }
    fun clearSelection() { _selectedScreenshotId.value = null }
    fun setFilter(filter: FilterOption) { _selectedFilter.value = filter }
    fun setSort(sort: SortOption) { _sortOption.value = sort }

    fun toggleSelectionMode() {
        _selectionMode.value = !_selectionMode.value
        if (!_selectionMode.value) _selectedIds.value = emptySet()
    }

    fun toggleSelected(id: Long) {
        _selectedIds.value = _selectedIds.value.toMutableSet().also { if (!it.add(id)) it.remove(id) }
    }

    fun clearSelectedIds() { _selectedIds.value = emptySet() }

    fun setFavorite(id: Long, favorite: Boolean) {
        viewModelScope.launch { repository.setFavorite(id, favorite) }
    }

    fun setFavorites(ids: List<Long>, favorite: Boolean) {
        viewModelScope.launch { repository.setFavorites(ids, favorite) }
    }

    fun retryOcr(id: Long, onQueued: (Boolean) -> Unit = {}) {
        viewModelScope.launch {
            val updated = repository.retryOcr(id)
            if (updated) OcrWorker.enqueueOcrWork(getApplication())
            onQueued(updated)
        }
    }

    fun refreshAndSync() {
        if (PermissionUtils.hasStoragePermission(getApplication())) {
            viewModelScope.launch {
                repository.syncWithMediaStore()
                OcrWorker.enqueueOcrWork(getApplication())
            }
        }
    }

    private fun getStartOfTodaySeconds(): Long = Calendar.getInstance().apply {
        set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
    }.timeInMillis / 1000L

    private fun getStartOfWeekSeconds(): Long = Calendar.getInstance().apply {
        firstDayOfWeek = Calendar.MONDAY
        set(Calendar.DAY_OF_WEEK, Calendar.MONDAY); set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
    }.timeInMillis / 1000L
}
