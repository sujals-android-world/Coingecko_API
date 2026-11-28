package com.example.coingeckoapi.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.coingeckoapi.presentation.coinViewModel.CreateAccountViewModel
import com.example.coingeckoapi.presentation.coinViewModel.DetailCoinViewmodel
import com.example.coingeckoapi.presentation.coinViewModel.PortfolioViewModel
import com.example.coingeckoapi.presentation.coinViewModel.PreferenceViewModel
import com.example.coingeckoapi.presentation.coinViewModel.TransactionViewmodel
import com.example.coingeckoapi.presentation.navigation.bottomNavigation.MainScreen
import com.example.coingeckoapi.presentation.screens.AllTransactionsScreen
import com.example.coingeckoapi.presentation.screens.DetailedCoin
import com.example.coingeckoapi.presentation.screens.CreateUserScreen
import com.example.coingeckoapi.presentation.screens.ProfileScreen
import kotlinx.coroutines.launch

@Composable
fun RootNavigationGraph(
    navHostController: NavHostController
) {
    val coroutineScope = rememberCoroutineScope()

    NavHost(navController = navHostController, startDestination = Routes.MAIN) {

        composable(Routes.MAIN) {
            MainScreen(rootNavController = navHostController)
        }

        composable(Routes.COIN_DETAIL) {
            val detailCoinViewmodel: DetailCoinViewmodel = hiltViewModel()
            val transactionViewModel: TransactionViewmodel = hiltViewModel()

            val detailState by detailCoinViewmodel.coinDetailState.collectAsStateWithLifecycle()
            val balance = detailCoinViewmodel.userBalance.collectAsStateWithLifecycle().value
            val totalCoin = transactionViewModel.userCoinTotal.collectAsStateWithLifecycle().value
            DetailedCoin(
                state = detailState,
                balance = balance,
                onConfirmTransaction = { transaction ->
                    coroutineScope.launch {
                        transactionViewModel.insertTransaction(transaction)
                    }
                },
                totalCoin = totalCoin
            )
        }

        composable(Routes.ALL_TRANSACTIONS) {
            val transactionViewModel: TransactionViewmodel = hiltViewModel()
            val allTransactions by transactionViewModel.getAllTransaction()
                .collectAsStateWithLifecycle(initialValue = emptyList())

            AllTransactionsScreen(
                transactions = allTransactions,
                onBackClick = { navHostController.popBackStack() }
            )
        }

        composable(Routes.CREATE_USER) {
            val viewmodel: CreateAccountViewModel = hiltViewModel()
            val preferenceViewmodel: PreferenceViewModel = hiltViewModel()
            val state = viewmodel.createAccountResult.collectAsStateWithLifecycle().value

            CreateUserScreen(
                result = state,
                onCreateUser = { userModel ->
                    viewmodel.createUser(userModel)
                },
                onUserCreated = {
                    preferenceViewmodel.saveUser(true)
                    navHostController.navigate(Routes.MAIN) {
                        popUpTo(Routes.CREATE_USER) {
                            inclusive = true
                        }
                    }
                }
            )
        }

        composable(Routes.PROFILE_SCREEN) {
            val viewmodel: PortfolioViewModel = hiltViewModel()
            val profileState = viewmodel.userDetail.collectAsStateWithLifecycle().value
            val createUserViewmodel: CreateAccountViewModel = hiltViewModel()
            val state = createUserViewmodel.createAccountResult.collectAsStateWithLifecycle().value

            ProfileScreen(
                user = profileState,
                onBackClick = { navHostController.popBackStack() },
                onUpdateClick = { userModel ->
                    createUserViewmodel.createUser(userModel)
                },
                result = state
            )
        }
    }
}