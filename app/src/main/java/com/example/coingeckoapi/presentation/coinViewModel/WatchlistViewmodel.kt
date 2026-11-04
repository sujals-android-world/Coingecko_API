package com.example.coingeckoapi.presentation.coinViewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.coingeckoapi.domain.model.CoinModel
import com.example.coingeckoapi.domain.repository.CoinRepository
import com.example.coingeckoapi.domain.repository.PreferenceRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.collections.emptyList

@HiltViewModel
class WatchlistViewmodel @Inject constructor (
    private val coinRepository: CoinRepository,
    private val repository: PreferenceRepository
)  : ViewModel() {

    val watchlistState: StateFlow<WatchlistState> = repository.getAllId()
        .flatMapLatest { ids ->
            coinRepository.getCoinsById(ids)
                .map { list ->
                    WatchlistState(userList = list, isSuccess = true, isLoading = false)
                }
                .onStart {
                    emit(WatchlistState(isLoading = true))
                }
                .catch { e ->
                    emit(WatchlistState(isError = e.localizedMessage ?: "An unexpected error occurred", isLoading = false))
                }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = WatchlistState(isLoading = true)
        )

    fun removeFromWatchList(id : String) {
        viewModelScope.launch {
            repository.removeFromWatchList(id)
        }
    }
}