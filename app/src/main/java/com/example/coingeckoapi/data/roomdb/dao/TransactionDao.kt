package com.example.coingeckoapi.data.roomdb.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.coingeckoapi.data.roomdb.entity.TransactionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TransactionDao {

    @Query("SELECT * FROM transactions")
    fun getAllTransactions(): Flow<List<TransactionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransaction(transaction: TransactionEntity)

    @Query("SELECT * FROM transactions WHERE coinId = :coinId")
    fun getTransactionsById(coinId: String): Flow<List<TransactionEntity>>

    // 1. Total bache hue coins (BUY plus, SELL minus)
    @Query("""
        SELECT COALESCE(
            SUM(
                CASE 
                    WHEN transactionType = 'BUY' THEN quantity 
                    WHEN transactionType = 'SELL' THEN -quantity 
                    ELSE 0.0 
                END
            ), 0.0
        ) 
        FROM transactions 
        WHERE coinId = :coinId
    """)
    fun getTotalCoinHold(coinId: String): Flow<Double?>

    // 2. Net Invested ₹ (₹500 BUY - ₹250 SELL = ₹250)
    @Query("""
        SELECT COALESCE(
            SUM(
                CASE 
                    WHEN transactionType = 'BUY' THEN total 
                    WHEN transactionType = 'SELL' THEN -total 
                    ELSE 0.0 
                END
            ), 0.0
        ) 
        FROM transactions 
        WHERE coinId = :coinId
    """)
    fun getNetInvestedAmount(coinId: String): Flow<Double>
}