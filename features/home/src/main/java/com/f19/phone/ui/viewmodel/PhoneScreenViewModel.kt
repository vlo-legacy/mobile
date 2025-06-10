package com.f19.phone.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.f19.local.model.CallLogEntry
import com.f19.local.repository.CallLogRepository
//import com.f19.phone.data.CallLogRepository
//import com.f19.phone.ui.view.CallLogEntry
//import com.f19.phone.ui.view.CallType
import com.f19.phone.ui.view.Seg
import com.f19.phone.ui.event.PhoneScreenEvent
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PhoneScreenViewModel @Inject constructor(
    application: Application
) : AndroidViewModel(application) {

    private val repo = CallLogRepository(application)

    // 1. Source data
    private val _allLogs     = MutableStateFlow<List<CallLogEntry>>(emptyList())
    // 2. UI state
    private val _searchQuery  = MutableStateFlow("")
    private val _segFilter    = MutableStateFlow(Seg.ALL)
    val segFilter = _segFilter.asStateFlow();
    // 3. Event channel
    private val _events       = Channel<PhoneScreenEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    // 4. Combined filtered list
    val filteredLogs: StateFlow<List<CallLogEntry>> =
        combine(_allLogs, _searchQuery, _segFilter) { logs, q, seg ->
            logs
                .filter { entry ->
                    when (seg) {
                        Seg.ALL      -> true
                        Seg.BLOCKED  -> entry.isBlocked
                        Seg.FAVORITE -> entry.isFavorite
                    }
                }
                .filter { entry ->
                    val term = q.trim().lowercase()
                    term.isEmpty() ||
                            entry.name.lowercase().contains(term)
//                            || entry.number.contains(term)
                }
        }
            .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    init {
        loadLogs()
    }

    private fun loadLogs() {
        viewModelScope.launch {
            // nếu muốn show shimmer/loading, có thể delay
            delay(200)
            _allLogs.value = repo.getCallLogs()
        }
    }

    /** pull-to-refresh hoặc khi permission thay đổi */
    fun refresh() = loadLogs()

    fun onSearchChange(q: String) {
        _searchQuery.value = q
    }

    fun onSegmentChange(seg: Seg) {
        _segFilter.value = seg
    }

    fun onDialPadClick() {
        viewModelScope.launch {
            _events.send(PhoneScreenEvent.LaunchDialPad)
        }
    }
}