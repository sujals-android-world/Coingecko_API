package com.example.coingeckoapi.presentation.coinViewModel

import android.util.Log
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.coingeckoapi.domain.repository.UserRepository
import com.example.coingeckoapi.domain.usacases.allCoinUseCases.CoinUseCases
import com.example.coingeckoapi.domain.usacases.transactionUseCases.AllTransactionUseCases
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DetailCoinViewmodel @Inject constructor(
    private val coinUseCases: CoinUseCases,
    private val transactionUseCases: AllTransactionUseCases,
    private val repository: UserRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val _userBalance = MutableStateFlow(0.0)
    val userBalance: StateFlow<Double> = _userBalance.asStateFlow()

    init {
        fetchUserBalance()
    }

    val coinDetailState: StateFlow<CoinDetailState> = savedStateHandle.get<String>("coinId")?.let { coinId ->
        coinUseCases.getCoin(ids = coinId)
            .map { list ->
                val matchedCoin = list.find { it.id.equals(coinId, ignoreCase = true) } ?: list.firstOrNull()
                CoinDetailState(coin = matchedCoin, isLoading = false)
            }
            .onStart {
                emit(CoinDetailState(isLoading = true))
            }
            .catch { e ->
                emit(CoinDetailState(isError = e.localizedMessage ?: "An unexpected error occurred", isLoading = false))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = CoinDetailState(isLoading = true)
            )
    } ?: kotlinx.coroutines.flow.flowOf(CoinDetailState(isError = "Coin ID not found"))
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = CoinDetailState(isError = "Coin ID not found")
        )

    val transactionState: StateFlow<TransactionByIDState>? = savedStateHandle.get<String>("coinId")?.let { coinId ->
        transactionUseCases.getTransactionById(coinId)
            .map { transaction ->
                TransactionByIDState(transaction = transaction, isLoading = false)
            }
            .onStart {
                emit(TransactionByIDState(isLoading = true))
            }
            .catch { e ->
                emit(TransactionByIDState(error = e.localizedMessage ?: "An unexpected error occurred", isLoading = false))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = TransactionByIDState(isLoading = true)
            )
    }

    private fun fetchUserBalance() {
        viewModelScope.launch {
            try {
                val balance = repository.getUserBalance()
                balance.collect { balance ->
                    _userBalance.value = balance
                }
            } catch (e: Exception) {
                Log.d("balance", "Error fetching balance: ${e.localizedMessage}")
                _userBalance.value = 0.0
            }
        }
    }
}