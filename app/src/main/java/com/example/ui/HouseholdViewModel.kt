package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.AssetEntity
import com.example.data.HouseholdRepository
import com.example.data.TransactionEntity
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class MarketPrice(
    val item: String,
    val initialPrice: Int,
    val priceSuffix: String, // "/kg", etc.
    val currentPrice: Int,
    val trend: String = "stable", // "up", "down", "stable"
    val icon: String
)

class HouseholdViewModel(private val repository: HouseholdRepository) : ViewModel() {

    val transactions: StateFlow<List<TransactionEntity>> = repository.allTransactions
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val assets: StateFlow<List<AssetEntity>> = repository.allAssets
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Financial summaries
    val incomeSum: StateFlow<Double> = transactions.map { list ->
        list.filter { t -> t.type == "income" }.sumOf { it.amount }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val expenseSum: StateFlow<Double> = transactions.map { list ->
        list.filter { t -> t.type == "expense" }.sumOf { it.amount }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val balance: StateFlow<Double> = combine(incomeSum, expenseSum) { income, expense ->
        income - expense
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val assetSum: StateFlow<Double> = assets.map { list ->
        list.sumOf { it.value }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    // Purbalingga Market Ticker Live Updates Simulation
    private val _marketPrices = MutableStateFlow(
        listOf(
            MarketPrice("Beras Premium", 14800, "/kg", 14800, "stable", "🍚"),
            MarketPrice("Beras Medium", 12500, "/kg", 12500, "stable", "🌾"),
            MarketPrice("Telur Ayam Ras", 29000, "/kg", 29000, "stable", "🥚"),
            MarketPrice("Gula Pasir", 18500, "/kg", 18500, "stable", "🧂"),
            MarketPrice("Minyak Goreng 2L", 34500, "", 34500, "stable", "🛢️"),
            MarketPrice("Cabe Rawit Merah", 80000, "/kg", 80000, "stable", "🌶️"),
            MarketPrice("Bawang Merah", 40000, "/kg", 40000, "stable", "🧅"),
            MarketPrice("Bawang Putih", 45000, "/kg", 45000, "stable", "🧄"),
            MarketPrice("Daging Ayam", 38000, "/kg", 38000, "stable", "🍗"),
            MarketPrice("Daging Sapi", 130000, "/kg", 130000, "stable", "🥩")
        )
    )
    val marketPrices: StateFlow<List<MarketPrice>> = _marketPrices.asStateFlow()

    init {
        // Pre-populate Database if empty
        viewModelScope.launch {
            transactions.first { it.isEmpty() }.let {
                // If it remains empty, insert some initial elegant data
                repository.insertTransaction(TransactionEntity(amount = 7500000.0, type = "income", category = "Gaji", date = "2026-06-10", description = "Gaji Utama Agus"))
                repository.insertTransaction(TransactionEntity(amount = 2500000.0, type = "income", category = "Bonus", date = "2026-06-11", description = "Freelance Project Triya"))
                repository.insertTransaction(TransactionEntity(amount = 350000.0, type = "expense", category = "Belanja", date = "2026-06-12", description = "Belanja Bulanan Alfamart"))
                repository.insertTransaction(TransactionEntity(amount = 120000.0, type = "expense", category = "Makanan", date = "2026-06-12", description = "Bakar Ayam Tradisional"))
            }
        }
        viewModelScope.launch {
            assets.first { it.isEmpty() }.let {
                repository.insertAsset(AssetEntity(name = "Motor Honda Vario", category = "Kendaraan", value = 18500000.0, purchaseDate = "2024-03-15", location = "Garasi", condition = "Sangat Baik"))
                repository.insertAsset(AssetEntity(name = "Laptop ASUS Triya", category = "Elektronik", value = 8200000.0, purchaseDate = "2025-01-10", location = "Kamar Utama", condition = "Sangat Baik"))
                repository.insertAsset(AssetEntity(name = "Kulkas Sharp 2 Pintu", category = "Elektronik", value = 3200000.0, purchaseDate = "2025-06-01", location = "Dapur", condition = "Baik"))
            }
        }

        // Live Ticker Fluctuation loops
        viewModelScope.launch {
            while (true) {
                delay(5000)
                _marketPrices.value = _marketPrices.value.map { item ->
                    if (Math.random() > 0.6) {
                        val change = ((-5..5).random()) * 100
                        if (change == 0) {
                            item.copy(trend = "stable")
                        } else {
                            val newValue = (item.currentPrice + change).coerceAtLeast(1000)
                            val newTrend = if (change > 0) "up" else "down"
                            item.copy(currentPrice = newValue, trend = newTrend)
                        }
                    } else {
                        if (Math.random() > 0.8) item.copy(trend = "stable") else item
                    }
                }
            }
        }
    }

    fun addTransaction(amount: Double, type: String, category: String, date: String, description: String) {
        viewModelScope.launch {
            repository.insertTransaction(
                TransactionEntity(
                    amount = amount,
                    type = type,
                    category = category,
                    date = date,
                    description = description
                )
            )
        }
    }

    fun deleteTransaction(id: Int) {
        viewModelScope.launch {
            repository.deleteTransaction(id)
        }
    }

    fun addAsset(name: String, category: String, value: Double, purchaseDate: String, location: String, condition: String) {
        viewModelScope.launch {
            repository.insertAsset(
                AssetEntity(
                    name = name,
                    category = category,
                    value = value,
                    purchaseDate = purchaseDate,
                    location = location,
                    condition = condition
                )
            )
        }
    }

    fun deleteAsset(id: Int) {
        viewModelScope.launch {
            repository.deleteAsset(id)
        }
    }
}

class HouseholdViewModelFactory(private val repository: HouseholdRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(HouseholdViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return HouseholdViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
