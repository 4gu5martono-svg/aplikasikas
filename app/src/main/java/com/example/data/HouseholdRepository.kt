package com.example.data

import kotlinx.coroutines.flow.Flow

class HouseholdRepository(private val householdDao: HouseholdDao) {
    val allTransactions: Flow<List<TransactionEntity>> = householdDao.getAllTransactions()
    val allAssets: Flow<List<AssetEntity>> = householdDao.getAllAssets()

    suspend fun insertTransaction(transaction: TransactionEntity) {
        householdDao.insertTransaction(transaction)
    }

    suspend fun deleteTransaction(id: Int) {
        householdDao.deleteTransactionById(id)
    }

    suspend fun insertAsset(asset: AssetEntity) {
        householdDao.insertAsset(asset)
    }

    suspend fun deleteAsset(id: Int) {
        householdDao.deleteAssetById(id)
    }
}
