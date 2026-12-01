package com.rafiq.quran.ui.adhkar

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rafiq.quran.data.model.AdhkarCatalog
import com.rafiq.quran.data.model.AdhkarCategory
import com.rafiq.quran.data.model.DhikrItem
import com.rafiq.quran.data.model.TasbihState
import com.rafiq.quran.data.preferences.TasbihPreferencesDataStore
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

enum class AdhkarSubTab(val titleAr: String) {
    ADHKAR("حصن المسلم"),
    TASBIH("المسبحة")
}

data class AdhkarMoreUiState(
    val activeSubTab: AdhkarSubTab = AdhkarSubTab.ADHKAR,
    val categories: List<AdhkarCategory> = AdhkarCatalog.categories,
    val selectedCategoryId: String = AdhkarCatalog.categories.first().id,
    val adhkarItems: List<DhikrItem> = AdhkarCatalog.items.filter { it.categoryId == AdhkarCatalog.categories.first().id },
    val dhikrCounts: Map<String, Int> = emptyMap(),
    val tasbih: TasbihState = TasbihState()
)

@HiltViewModel
class AdhkarAndMoreViewModel @Inject constructor(
    private val tasbihPreferences: TasbihPreferencesDataStore
) : ViewModel() {

    private val _activeSubTab = MutableStateFlow(AdhkarSubTab.ADHKAR)
    private val _selectedCategoryId = MutableStateFlow(AdhkarCatalog.categories.first().id)
    private val _dhikrCounts = MutableStateFlow<Map<String, Int>>(emptyMap())

    val uiState: StateFlow<AdhkarMoreUiState> = combine(
        _activeSubTab,
        _selectedCategoryId,
        _dhikrCounts,
        tasbihPreferences.tasbihStateFlow
    ) { subTab, catId, counts, tasbih ->
        AdhkarMoreUiState(
            activeSubTab = subTab,
            selectedCategoryId = catId,
            adhkarItems = AdhkarCatalog.items.filter { it.categoryId == catId },
            dhikrCounts = counts,
            tasbih = tasbih
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = AdhkarMoreUiState()
    )

    fun selectSubTab(tab: AdhkarSubTab) {
        _activeSubTab.value = tab
    }

    fun selectCategory(categoryId: String) {
        _selectedCategoryId.value = categoryId
    }

    fun incrementDhikr(item: DhikrItem) {
        val current = _dhikrCounts.value[item.id] ?: 0
        if (current < item.targetCount) {
            _dhikrCounts.value = _dhikrCounts.value + (item.id to (current + 1))
        }
    }

    fun resetCategoryCounters() {
        val visibleIds = uiState.value.adhkarItems.map { it.id }.toSet()
        _dhikrCounts.value = _dhikrCounts.value.filterKeys { it !in visibleIds }
    }

    fun incrementTasbih() {
        viewModelScope.launch { tasbihPreferences.incrementCount() }
    }

    fun resetTasbih() {
        viewModelScope.launch { tasbihPreferences.resetCurrentCount() }
    }

    fun setTasbihTarget(target: Int) {
        viewModelScope.launch { tasbihPreferences.setTargetCount(target) }
    }

    fun setTasbihPhrase(phrase: String) {
        viewModelScope.launch { tasbihPreferences.setSelectedPhrase(phrase) }
    }
}
