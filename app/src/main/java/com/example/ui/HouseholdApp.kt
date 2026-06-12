package com.example.ui

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.AssetEntity
import com.example.data.TransactionEntity
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.*

// --- Utility Functions ---
fun formatIDR(amount: Double): String {
    val formatter = NumberFormat.getCurrencyInstance(Locale("id", "ID"))
    formatter.maximumFractionDigits = 0
    return formatter.format(amount)
}

fun formatPriceNumber(number: Int): String {
    return NumberFormat.getNumberInstance(Locale("id", "ID")).format(number)
}

fun formatDate(dateString: String): String {
    return try {
        val parser = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val date = parser.parse(dateString) ?: Date()
        val formatter = SimpleDateFormat("d MMMM yyyy", Locale("id", "ID"))
        formatter.format(date)
    } catch (e: Exception) {
        dateString
    }
}

// --- Main App Component ---
@Composable
fun HouseholdApp(viewModel: HouseholdViewModel) {
    val transactions by viewModel.transactions.collectAsState()
    val assets by viewModel.assets.collectAsState()
    val marketPrices by viewModel.marketPrices.collectAsState()

    val incomeSum by viewModel.incomeSum.collectAsState()
    val expenseSum by viewModel.expenseSum.collectAsState()
    val balance by viewModel.balance.collectAsState()
    val assetSum by viewModel.assetSum.collectAsState()

    var activeTab by rememberSaveable { mutableStateOf("dash_money") }
    var showDialog by rememberSaveable { mutableStateOf(false) }
    var dialogType by rememberSaveable { mutableStateOf("expense") }

    val configuration = LocalConfiguration.current
    val isExpanded = configuration.screenWidthDp >= 600

    // Main Gradient Background
    val appBackground = Brush.linearGradient(
        colors = listOf(
            Color(0xFFEEF2F6), // soft grey-indigo
            Color(0xFFF3F0F8), // soft purple
            Color(0xFFFCE7F3)  // soft pink-pearl
        )
    )

    Scaffold(
        topBar = {
            Column {
                // Bismillah Ticker
                BismillahBanner()
                // Market Price Ticker
                LiveMarketPriceTicker(marketPrices = marketPrices)
            }
        },
        bottomBar = {
            // Adaptive Navigation (Mobile only)
            if (!isExpanded) {
                NavigationBar(
                    containerColor = Color.White.copy(alpha = 0.92f),
                    tonalElevation = 8.dp
                ) {
                    val tabs = listOf(
                        Triple("dash_money", "Uang", Icons.Default.Wallet),
                        Triple("dash_asset", "Aset", Icons.Default.Dashboard),
                        Triple("finance", "Transaksi", Icons.Default.ReceiptLong),
                        Triple("assets", "Inventaris", Icons.Default.Inventory)
                    )
                    tabs.forEach { (tabId, label, icon) ->
                        val selected = activeTab == tabId
                        NavigationBarItem(
                            selected = selected,
                            onClick = { activeTab = tabId },
                            icon = { Icon(icon, contentDescription = label, modifier = Modifier.size(24.dp)) },
                            label = { Text(label, fontSize = 10.sp, fontWeight = FontWeight.Bold) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = Color(0xFF6366F1), // indigo-500
                                selectedTextColor = Color(0xFF6366F1),
                                indicatorColor = Color(0xFFECECFE),
                                unselectedIconColor = Color(0xFF94A3B8),
                                unselectedTextColor = Color(0xFF94A3B8)
                            )
                        )
                    }
                }
            }
        },
        modifier = Modifier.background(appBackground),
        containerColor = Color.Transparent
    ) { innerPadding ->
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Adaptive Navigation (Tablet/Desktop NavigationRail)
            if (isExpanded) {
                NavigationRail(
                    containerColor = Color.White.copy(alpha = 0.8f),
                    modifier = Modifier.fillMaxHeight(),
                    header = {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(vertical = 16.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .background(Color(0xFF6366F1), shape = RoundedCornerShape(12.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.Wallet, contentDescription = null, tint = Color.White)
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                "Agus & Triya",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF334155)
                            )
                        }
                    }
                ) {
                    val tabs = listOf(
                        Triple("dash_money", "Dasbor Uang", Icons.Default.Wallet),
                        Triple("dash_asset", "Dasbor Aset", Icons.Default.Dashboard),
                        Triple("finance", "Transaksi", Icons.Default.ReceiptLong),
                        Triple("assets", "Inventaris", Icons.Default.Inventory)
                    )
                    Spacer(modifier = Modifier.weight(1f))
                    tabs.forEach { (tabId, label, icon) ->
                        val selected = activeTab == tabId
                        NavigationRailItem(
                            selected = selected,
                            onClick = { activeTab = tabId },
                            icon = { Icon(icon, contentDescription = label) },
                            label = { Text(label, fontWeight = FontWeight.Bold) },
                            colors = NavigationRailItemDefaults.colors(
                                selectedIconColor = Color(0xFF6366F1),
                                selectedTextColor = Color(0xFF6366F1),
                                indicatorColor = Color(0xFFECECFE),
                                unselectedIconColor = Color(0xFF94A3B8),
                                unselectedTextColor = Color(0xFF94A3B8)
                            ),
                            modifier = Modifier.padding(vertical = 4.dp)
                        )
                    }
                    Spacer(modifier = Modifier.weight(1f))
                    Text(
                        text = "v1.0",
                        fontSize = 11.sp,
                        color = Color.LightGray,
                        modifier = Modifier.padding(bottom = 16.dp)
                    )
                }
            }

            // Main Interactive Display Window
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                when (activeTab) {
                    "dash_money" -> DashboardMoneyTab(
                        transactions = transactions,
                        incomeSum = incomeSum,
                        expenseSum = expenseSum,
                        balance = balance,
                        onOpenRecordDialog = { type ->
                            dialogType = type
                            showDialog = true
                        }
                    )
                    "dash_asset" -> DashboardAssetTab(
                        assets = assets,
                        assetSum = assetSum,
                        onNavigateToInventory = { activeTab = "assets" }
                    )
                    "finance" -> FinanceLedgerTab(
                        transactions = transactions,
                        onDelete = { id -> viewModel.deleteTransaction(id) },
                        onOpenRecordDialog = { type ->
                            dialogType = type
                            showDialog = true
                        }
                    )
                    "assets" -> AssetInventoryTab(
                        assets = assets,
                        onAddAsset = { name, category, value, date, location, condition ->
                            viewModel.addAsset(name, category, value, date, location, condition)
                        },
                        onDeleteAsset = { id -> viewModel.deleteAsset(id) }
                    )
                }
            }
        }
    }

    // Modal Transaction Dialog
    if (showDialog) {
        TransactionRecordDialog(
            type = dialogType,
            onClose = { showDialog = false },
            onSubmit = { amount, category, date, description ->
                viewModel.addTransaction(amount, dialogType, category, date, description)
                showDialog = false
            }
        )
    }
}

// --- Bismillah Header ---
@Composable
fun BismillahBanner() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFF0F9F6E)) // Emerald Green
            .padding(vertical = 4.dp)
            .basicMarquee(iterations = Int.MAX_VALUE, velocity = 40.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ",
            fontFamily = FontFamily.Serif,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            modifier = Modifier.padding(horizontal = 8.dp)
        )
        Text(
            text = "•",
            color = Color(0xFFA7F3D0),
            modifier = Modifier.padding(horizontal = 4.dp)
        )
        Text(
            text = "Dengan menyebut nama Allah Yang Maha Pengasih lagi Maha Penyayang",
            fontSize = 12.sp,
            fontStyle = FontStyle.Italic,
            color = Color(0xFFECFDF5),
            modifier = Modifier.padding(horizontal = 8.dp)
        )
        Text(
            text = "•",
            color = Color(0xFFA7F3D0),
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 4.dp)
        )
    }
}

// --- Live Market Price Marquee Ticker ---
@Composable
fun LiveMarketPriceTicker(marketPrices: List<MarketPrice>) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFFF59E0B)) // Amber
            .height(38.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier
                .background(Color(0xFFD97706)) // Amber Darker
                .padding(horizontal = 12.dp)
                .fillMaxHeight(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.TrendingUp,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "HARGA PASAR PURBALINGGA",
                fontSize = 11.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White,
                letterSpacing = 0.5.sp
            )
        }

        // Horizontal scrolling marquee containing livestock, grain, and general kitchen supplies
        Row(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .basicMarquee(iterations = Int.MAX_VALUE, velocity = 50.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            marketPrices.forEach { price ->
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 12.dp)
                ) {
                    Text(text = price.icon, fontSize = 16.sp)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = price.item,
                        fontSize = 13.sp,
                        color = Color(0xFFFEF3C7),
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.width(6.dp))

                    val trendBgColor = when (price.trend) {
                        "up" -> Color(0xFFEF4444) // custom red
                        "down" -> Color(0xFF10B981) // custom green
                        else -> Color(0xFFC2410C) // stable amber dark
                    }

                    Box(
                        modifier = Modifier
                            .background(trendBgColor, shape = RoundedCornerShape(6.dp))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "Rp${formatPriceNumber(price.currentPrice)}${price.priceSuffix}",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White
                        )
                    }

                    Spacer(modifier = Modifier.width(4.dp))
                    when (price.trend) {
                        "up" -> Icon(
                            imageVector = Icons.Default.TrendingUp,
                            contentDescription = "Naik",
                            tint = Color(0xFFFEE2E2),
                            modifier = Modifier.size(14.dp)
                        )
                        "down" -> Icon(
                            imageVector = Icons.Default.TrendingDown,
                            contentDescription = "Turun",
                            tint = Color(0xFFD1FAE5),
                            modifier = Modifier.size(14.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Text("|", color = Color(0xFFFCD34D), fontSize = 13.sp)
                }
            }
        }
    }
}

// --- Tab 1: Dashboard Money ---
@Composable
fun DashboardMoneyTab(
    transactions: List<TransactionEntity>,
    incomeSum: Double,
    expenseSum: Double,
    balance: Double,
    onOpenRecordDialog: (String) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(vertical = 12.dp)
    ) {
        item {
            Column {
                Text(
                    text = "Dasbor Keuangan",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Black,
                    color = Color(0xFF1E293B)
                )
                Text(
                    text = "Pantau arus kas dan ketersediaan saldo rumah tangga Anda.",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color(0xFF64748B)
                )
            }
        }

        // Total Master Balance Card
        item {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(
                                colors = listOf(Color(0xFF2DD4BF), Color(0xFF059669)) // Teal to Emerald
                            )
                        )
                        .padding(24.dp)
                ) {
                    Column {
                        Text(
                            text = "Total Saldo Saat Ini",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = Color(0xFFE6FDF5)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = formatIDR(balance),
                            fontWeight = FontWeight.Black,
                            fontSize = 32.sp,
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Box(
                            modifier = Modifier
                                .background(Color.Black.copy(alpha = 0.15f), shape = RoundedCornerShape(50))
                                .padding(horizontal = 12.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "Total Pemasukan dikurangi Total Pengeluaran",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFCCFBEE)
                            )
                        }
                    }
                }
            }
        }

        // Quick Entry Actions Buttons
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Catat Pemasukan
                Card(
                    onClick = { onOpenRecordDialog("income") },
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF10B981)),
                    modifier = Modifier
                        .weight(1f)
                        .height(86.dp)
                ) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                            modifier = Modifier.padding(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .background(Color.White.copy(alpha = 0.2f), shape = RoundedCornerShape(12.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.TrendingUp, contentDescription = null, tint = Color.White)
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = "Catat\nPemasukan",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White,
                                lineHeight = 16.sp
                            )
                        }
                    }
                }

                // Catat Pengeluaran
                Card(
                    onClick = { onOpenRecordDialog("expense") },
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFF43F5E)),
                    modifier = Modifier
                        .weight(1f)
                        .height(86.dp)
                ) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                            modifier = Modifier.padding(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .background(Color.White.copy(alpha = 0.2f), shape = RoundedCornerShape(12.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.TrendingDown, contentDescription = null, tint = Color.White)
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = "Catat\nPengeluaran",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White,
                                lineHeight = 16.sp
                            )
                        }
                    }
                }
            }
        }

        // Sub Income and Expense Statistics Indicators
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Income statistics Card
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.82f)),
                    modifier = Modifier.weight(1f)
                ) {
                    Row(
                        modifier = Modifier
                            .padding(16.dp)
                            .fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = "TOTAL PEMASUKAN",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF64748B)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = formatIDR(incomeSum),
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Black,
                                color = Color(0xFF0F766E)
                            )
                        }
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .background(Color(0xFFE6FDF5), shape = RoundedCornerShape(10.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.TrendingUp, contentDescription = null, tint = Color(0xFF10B981))
                        }
                    }
                }

                // Expense statistics Card
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.82f)),
                    modifier = Modifier.weight(1f)
                ) {
                    Row(
                        modifier = Modifier
                            .padding(16.dp)
                            .fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = "TOTAL PENGELUARAN",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF64748B)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = formatIDR(expenseSum),
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Black,
                                color = Color(0xFF9F1239)
                            )
                        }
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .background(Color(0xFFFFE4E6), shape = RoundedCornerShape(10.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.TrendingDown, contentDescription = null, tint = Color(0xFFF43F5E))
                        }
                    }
                }
            }
        }

        // Recent Transactions Header
        item {
            Text(
                text = "Riwayat Transaksi Terakhir",
                fontSize = 16.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color(0xFF334155),
                modifier = Modifier.padding(top = 8.dp)
            )
        }

        // Transactions list (max 5)
        val recentList = transactions.take(5)
        if (recentList.isEmpty()) {
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Belum ada transaksi tercatat.",
                            color = Color.Gray,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        } else {
            items(recentList) { transaction ->
                TransactionRow(transaction = transaction, onDelete = null)
            }
        }
    }
}

// --- Tab 2: Dashboard Asset ---
@Composable
fun DashboardAssetTab(
    assets: List<AssetEntity>,
    assetSum: Double,
    onNavigateToInventory: () -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(vertical = 12.dp)
    ) {
        item {
            Column {
                Text(
                    text = "Dasbor Kekayaan Aset",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Black,
                    color = Color(0xFF1E293B)
                )
                Text(
                    text = "Ringkasan estimasi nilai aset dan daftar barang berharga Anda.",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color(0xFF64748B)
                )
            }
        }

        // Total Master Asset Wallet Card
        item {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(
                                colors = listOf(Color(0xFF6366F1), Color(0xFF8B5CF6)) // Indigo to Violet
                            )
                        )
                        .padding(24.dp)
                ) {
                    Column {
                        Text(
                            text = "Total Nilai Aset",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = Color(0xFFEEF2F6)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = formatIDR(assetSum),
                            fontWeight = FontWeight.Black,
                            fontSize = 32.sp,
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Box(
                            modifier = Modifier
                                .background(Color.Black.copy(alpha = 0.15f), shape = RoundedCornerShape(50))
                                .padding(horizontal = 12.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "Estimasi kekayaan dari ${assets.size} item properti & barang",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFE0E7FF)
                            )
                        }
                    }
                }
            }
        }

        // Action Buttons
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Catat Aset Baru
                Card(
                    onClick = onNavigateToInventory,
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF4338CA)),
                    modifier = Modifier
                        .weight(1f)
                        .height(86.dp)
                ) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                            modifier = Modifier.padding(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .background(Color.White.copy(alpha = 0.2f), shape = RoundedCornerShape(12.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.Add, contentDescription = null, tint = Color.White)
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = "Catat\nAset Baru",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White,
                                lineHeight = 16.sp
                            )
                        }
                    }
                }

                // Kelola Inventaris
                Card(
                    onClick = onNavigateToInventory,
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF7C3AED)),
                    modifier = Modifier
                        .weight(1f)
                        .height(86.dp)
                ) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                            modifier = Modifier.padding(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .background(Color.White.copy(alpha = 0.2f), shape = RoundedCornerShape(12.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.Build, contentDescription = null, tint = Color.White)
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = "Kelola\nInventaris",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White,
                                lineHeight = 16.sp
                            )
                        }
                    }
                }
            }
        }

        // Highest Value Assets Table Header
        item {
            Text(
                text = "Daftar Aset Bernilai Tertinggi",
                fontSize = 16.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color(0xFF334155),
                modifier = Modifier.padding(top = 8.dp)
            )
        }

        // List top Assets
        val sortedAssets = assets.sortedByDescending { it.value }.take(5)
        if (sortedAssets.isEmpty()) {
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Belum ada aset tercatat.",
                            color = Color.Gray,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        } else {
            items(sortedAssets) { asset ->
                AssetRow(asset = asset, onDelete = null)
            }
        }
    }
}

// --- Tab 3: Finance Ledger Ledger Tab ---
@Composable
fun FinanceLedgerTab(
    transactions: List<TransactionEntity>,
    onDelete: (Int) -> Unit,
    onOpenRecordDialog: (String) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategoryFilter by remember { mutableStateOf("Semua") }

    val filteredTransactions = remember(transactions, searchQuery, selectedCategoryFilter) {
        transactions.filter { tx ->
            val queryMatch = tx.description.lowercase().contains(searchQuery.lowercase()) ||
                    tx.category.lowercase().contains(searchQuery.lowercase())
            val categoryMatch = selectedCategoryFilter == "Semua" || tx.category == selectedCategoryFilter
            queryMatch && categoryMatch
        }
    }

    val categoriesList = remember(transactions) {
        listOf("Semua") + transactions.map { it.category }.distinct()
    }

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Column(modifier = Modifier.padding(top = 12.dp)) {
            Text(
                text = "Manajemen Keuangan",
                fontSize = 24.sp,
                fontWeight = FontWeight.Black,
                color = Color(0xFF1E293B)
            )
            Text(
                text = "Catat, cari, dan pantau seluruh arus kas rumah tangga.",
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = Color(0xFF64748B)
            )
        }

        // Record Quick Adds Strip
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Button(
                onClick = { onOpenRecordDialog("income") },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981)),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(52.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Add, contentDescription = null, tint = Color.White)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Tambah Pemasukan", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
            }

            Button(
                onClick = { onOpenRecordDialog("expense") },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF43F5E)),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(52.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Remove, contentDescription = null, tint = Color.White)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Tambah Pengeluaran", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
            }
        }

        // Ledger Controls Box
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.9f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                // Search field
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Cari rincian transaksi...", fontSize = 13.sp) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = Color.Gray) },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(Icons.Default.Clear, contentDescription = "Clear", tint = Color.Gray)
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color(0xFF6366F1),
                        unfocusedBorderColor = Color(0xFFE2E8F0)
                    )
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Scrollable category filters
                Text(
                    text = "Filter Kategori:",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF64748B),
                    modifier = Modifier.padding(bottom = 6.dp)
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    categoriesList.take(6).forEach { cat ->
                        val isSelected = selectedCategoryFilter == cat
                        val bgChip = if (isSelected) Color(0xFF6366F1) else Color(0xFFF1F5F9)
                        val textChip = if (isSelected) Color.White else Color(0xFF475569)
                        Box(
                            modifier = Modifier
                                .background(bgChip, shape = RoundedCornerShape(50))
                                .clickable { selectedCategoryFilter = cat }
                                .padding(horizontal = 14.dp, vertical = 6.dp)
                        ) {
                            Text(cat, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = textChip)
                        }
                    }
                }
            }
        }

        // Main Ledger List
        Card(
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.72f)),
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color.White.copy(alpha = 0.5f))
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Riwayat Transaksi",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = Color(0xFF1E293B)
                    )
                    Box(
                        modifier = Modifier
                            .background(Color(0xFFEEF2F6), shape = RoundedCornerShape(50))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            "${filteredTransactions.size} Transaksi",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFF4F46E5)
                        )
                    }
                }

                if (filteredTransactions.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            "Tidak ada transaksi yang cocok.",
                            color = Color.Gray,
                            fontWeight = FontWeight.Medium
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(filteredTransactions) { transaction ->
                            TransactionRow(transaction = transaction, onDelete = onDelete)
                        }
                    }
                }
            }
        }
    }
}

// --- Tab 4: Assets Inventory Tab ---
@Composable
fun AssetInventoryTab(
    assets: List<AssetEntity>,
    onAddAsset: (String, String, Double, String, String, String) -> Unit,
    onDeleteAsset: (Int) -> Unit
) {
    // Form States
    var assetName by remember { mutableStateOf("") }
    var assetCategory by remember { mutableStateOf("Elektronik") }
    var assetValue by remember { mutableStateOf("") }
    var assetLocation by remember { mutableStateOf("Ruang Keluarga") }
    var assetCondition by remember { mutableStateOf("Sangat Baik") }
    var assetPurchaseDate by remember {
        val today = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
        mutableStateOf(today)
    }

    val assetCategories = listOf("Properti", "Kendaraan", "Elektronik", "Furnitur", "Perhiasan", "Peralatan", "Lainnya")
    val conditions = listOf("Sangat Baik", "Baik", "Sedang", "Perlu Perbaikan", "Rusak")
    val locations = listOf("Ruang Tamu", "Ruang Keluarga", "Kamar Utama", "Dapur", "Garasi", "Gudang", "Lainnya")

    val configuration = LocalConfiguration.current
    val isTablet = configuration.screenWidthDp >= 768

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Column(modifier = Modifier.padding(top = 12.dp)) {
            Text(
                text = "Manajemen Aset Rumah",
                fontSize = 24.sp,
                fontWeight = FontWeight.Black,
                color = Color(0xFF1E293B)
            )
            Text(
                text = "Inventarisasi barang-barang berharga dan estimasi nilainya.",
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = Color(0xFF64748B)
            )
        }

        // Layout adapts beautifully based on tablet vs phone screen size
        if (isTablet) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Column 1: Asset Form
                Box(modifier = Modifier.width(320.dp)) {
                    AssetInputForm(
                        assetName = assetName,
                        assetCategory = assetCategory,
                        assetValue = assetValue,
                        assetLocation = assetLocation,
                        assetCondition = assetCondition,
                        assetPurchaseDate = assetPurchaseDate,
                        categories = assetCategories,
                        conditions = conditions,
                        locations = locations,
                        onNameChange = { assetName = it },
                        onCategoryChange = { assetCategory = it },
                        onValueChange = { assetValue = it },
                        onLocationChange = { assetLocation = it },
                        onConditionChange = { assetCondition = it },
                        onDateChange = { assetPurchaseDate = it },
                        onSubmit = {
                            val valueDouble = assetValue.toDoubleOrNull() ?: 0.0
                            if (assetName.isNotBlank() && valueDouble > 0) {
                                onAddAsset(assetName, assetCategory, valueDouble, assetPurchaseDate, assetLocation, assetCondition)
                                // resetting text states
                                assetName = ""
                                assetValue = ""
                            }
                        }
                    )
                }

                // Column 2: Inventory List Table
                Box(modifier = Modifier.weight(1f)) {
                    AssetInventoryList(
                        assets = assets,
                        onDeleteAsset = onDeleteAsset
                    )
                }
            }
        } else {
            // Mobile stacked scrollable layout
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                AssetInputForm(
                    assetName = assetName,
                    assetCategory = assetCategory,
                    assetValue = assetValue,
                    assetLocation = assetLocation,
                    assetCondition = assetCondition,
                    assetPurchaseDate = assetPurchaseDate,
                    categories = assetCategories,
                    conditions = conditions,
                    locations = locations,
                    onNameChange = { assetName = it },
                    onCategoryChange = { assetCategory = it },
                    onValueChange = { assetValue = it },
                    onLocationChange = { assetLocation = it },
                    onConditionChange = { assetCondition = it },
                    onDateChange = { assetPurchaseDate = it },
                    onSubmit = {
                        val valueDouble = assetValue.toDoubleOrNull() ?: 0.0
                        if (assetName.isNotBlank() && valueDouble > 0) {
                            onAddAsset(assetName, assetCategory, valueDouble, assetPurchaseDate, assetLocation, assetCondition)
                            assetName = ""
                            assetValue = ""
                        }
                    }
                )

                Box(modifier = Modifier.height(450.dp)) {
                    AssetInventoryList(
                        assets = assets,
                        onDeleteAsset = onDeleteAsset
                    )
                }
            }
        }
    }
}

// --- Asset Input Form Sub-Component ---
@Composable
fun AssetInputForm(
    assetName: String,
    assetCategory: String,
    assetValue: String,
    assetLocation: String,
    assetCondition: String,
    assetPurchaseDate: String,
    categories: List<String>,
    conditions: List<String>,
    locations: List<String>,
    onNameChange: (String) -> Unit,
    onCategoryChange: (String) -> Unit,
    onValueChange: (String) -> Unit,
    onLocationChange: (String) -> Unit,
    onConditionChange: (String) -> Unit,
    onDateChange: (String) -> Unit,
    onSubmit: () -> Unit
) {
    var expandedCat by remember { mutableStateOf(false) }
    var expandedCond by remember { mutableStateOf(false) }
    var expandedLoc by remember { mutableStateOf(false) }

    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.88f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                "Tambah Aset",
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = Color(0xFF1E293B)
            )

            // Asset Name
            OutlinedTextField(
                value = assetName,
                onValueChange = onNameChange,
                label = { Text("Nama Barang") },
                placeholder = { Text("Cth: Kulkas Sharp") },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Color(0xFF6366F1),
                    unfocusedBorderColor = Color(0xFFE2E8F0)
                )
            )

            // Estimasi value double numeric
            OutlinedTextField(
                value = assetValue,
                onValueChange = onValueChange,
                label = { Text("Estimasi Nilai (Rp)") },
                placeholder = { Text("0") },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Color(0xFF6366F1),
                    unfocusedBorderColor = Color(0xFFE2E8F0)
                )
            )

            // Category & Condition drops
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Category drop
                Box(modifier = Modifier.weight(1f)) {
                    OutlinedButton(
                        onClick = { expandedCat = true },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFF334155))
                    ) {
                        Text(assetCategory, maxLines = 1, fontSize = 12.sp)
                    }
                    DropdownMenu(
                        expanded = expandedCat,
                        onDismissRequest = { expandedCat = false }
                    ) {
                        categories.forEach { cat ->
                            DropdownMenuItem(
                                text = { Text(cat) },
                                onClick = {
                                    onCategoryChange(cat)
                                    expandedCat = false
                                }
                            )
                        }
                    }
                }

                // Condition drop
                Box(modifier = Modifier.weight(1f)) {
                    OutlinedButton(
                        onClick = { expandedCond = true },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFF334155))
                    ) {
                        Text(assetCondition, maxLines = 1, fontSize = 12.sp)
                    }
                    DropdownMenu(
                        expanded = expandedCond,
                        onDismissRequest = { expandedCond = false }
                    ) {
                        conditions.forEach { cond ->
                            DropdownMenuItem(
                                text = { Text(cond) },
                                onClick = {
                                    onConditionChange(cond)
                                    expandedCond = false
                                }
                            )
                        }
                    }
                }
            }

            // Location
            Box(modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(
                    onClick = { expandedLoc = true },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFF334155))
                ) {
                    Text("Lokasi: $assetLocation", fontSize = 13.sp)
                }
                DropdownMenu(
                    expanded = expandedLoc,
                    onDismissRequest = { expandedLoc = false }
                ) {
                    locations.forEach { loc ->
                        DropdownMenuItem(
                            text = { Text(loc) },
                            onClick = {
                                onLocationChange(loc)
                                expandedLoc = false
                            }
                        )
                    }
                }
            }

            // Purchase Date input
            OutlinedTextField(
                value = assetPurchaseDate,
                onValueChange = onDateChange,
                label = { Text("Tanggal Pembelian (YYYY-MM-DD)") },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Color(0xFF6366F1),
                    unfocusedBorderColor = Color(0xFFE2E8F0)
                )
            )

            // Submit Button
            Button(
                onClick = onSubmit,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6366F1)),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp)
                    .height(52.dp)
            ) {
                Text("Simpan Aset", fontWeight = FontWeight.Bold, fontSize = 14.sp)
            }
        }
    }
}

// --- Asset Inventory List ---
@Composable
fun AssetInventoryList(
    assets: List<AssetEntity>,
    onDeleteAsset: (Int) -> Unit
) {
    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.72f)),
        modifier = Modifier.fillMaxSize()
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White.copy(alpha = 0.5f))
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "Daftar Inventaris",
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = Color(0xFF1E293B)
                )
                Box(
                    modifier = Modifier
                        .background(Color(0xFFEEF2F6), shape = RoundedCornerShape(50))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        "${assets.size} Item Aset",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFF6366F1)
                    )
                }
            }

            if (assets.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "Belum ada aset tercatat.",
                        color = Color.Gray,
                        fontWeight = FontWeight.Medium
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(assets) { asset ->
                        AssetRow(asset = asset, onDelete = onDeleteAsset)
                    }
                }
            }
        }
    }
}

// --- Individual Transaction Visual Row ---
@Composable
fun TransactionRow(
    transaction: TransactionEntity,
    onDelete: ((Int) -> Unit)?
) {
    val isIncome = transaction.type == "income"
    val accentBg = if (isIncome) Color(0xFFECFDF5) else Color(0xFFFFF1F2)
    val accentBorder = if (isIncome) Color(0xFFA7F3D0) else Color(0xFFFECDD3)
    val tintColor = if (isIncome) Color(0xFF059669) else Color(0xFFE11D48)

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .background(accentBg, shape = RoundedCornerShape(12.dp))
                        .background(Color.Transparent),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isIncome) Icons.Default.AddCircle else Icons.Default.RemoveCircle,
                        contentDescription = null,
                        tint = tintColor,
                        modifier = Modifier.size(24.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = transaction.description,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = Color(0xFF1E293B)
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(top = 2.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .background(Color(0xFFF1F5F9), shape = RoundedCornerShape(4.dp))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                transaction.category,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF475569)
                            )
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = formatDate(transaction.date),
                            fontSize = 11.sp,
                            color = Color(0xFF64748B),
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "${if (isIncome) "+" else "-"}${formatIDR(transaction.amount)}",
                    fontWeight = FontWeight.Black,
                    fontSize = 14.sp,
                    color = if (isIncome) Color(0xFF10B981) else Color(0xFF334155)
                )

                if (onDelete != null) {
                    Spacer(modifier = Modifier.width(8.dp))
                    IconButton(
                        onClick = { onDelete(transaction.id) },
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Hapus",
                            tint = Color(0xFFFDA4AF),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}

// --- Individual Asset Visual Row ---
@Composable
fun AssetRow(
    asset: AssetEntity,
    onDelete: ((Int) -> Unit)?
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .background(Color(0xFFEEF2F6), shape = RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Inventory,
                        contentDescription = null,
                        tint = Color(0xFF6366F1),
                        modifier = Modifier.size(22.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = asset.name,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = Color(0xFF1E293B)
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = asset.category,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF6366F1)
                        )
                        Text("•", color = Color.Gray, fontSize = 10.sp)
                        Text(
                            text = asset.location,
                            fontSize = 11.sp,
                            color = Color(0xFF64748B),
                            fontWeight = FontWeight.Medium
                        )
                        Text("•", color = Color.Gray, fontSize = 10.sp)
                        Text(
                            text = asset.condition,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (asset.condition == "Rusak") Color.Red else Color(0xFF0F766E)
                        )
                    }
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = formatIDR(asset.value),
                    fontWeight = FontWeight.Black,
                    fontSize = 14.sp,
                    color = Color(0xFF334155)
                )

                if (onDelete != null) {
                    Spacer(modifier = Modifier.width(8.dp))
                    IconButton(
                        onClick = { onDelete(asset.id) },
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Hapus",
                            tint = Color(0xFFFDA4AF),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}

// --- Transaction Input Dialogue Dialog Component ---
@Composable
fun TransactionRecordDialog(
    type: String,
    onClose: () -> Unit,
    onSubmit: (Double, String, String, String) -> Unit
) {
    val isIncome = type == "income"
    var amount by remember { mutableStateOf("") }
    var category by remember { mutableStateOf(if (isIncome) "Gaji" else "Belanja") }
    var description by remember { mutableStateOf("") }
    var txDate by remember {
        val today = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
        mutableStateOf(today)
    }

    val incomeCategories = listOf("Gaji", "Bonus", "Investasi", "Hadiah", "Lainnya")
    val expenseCategories = listOf("Belanja", "Tagihan", "Transportasi", "Makanan", "Kesehatan", "Pendidikan", "Hiburan", "Lainnya")
    val categories = if (isIncome) incomeCategories else expenseCategories

    var dropExpanded by remember { mutableStateOf(false) }

    Dialog(onDismissRequest = onClose) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Catat ${if (isIncome) "Pemasukan" else "Pengeluaran"}",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (isIncome) Color(0xFF10B981) else Color(0xFFF43F5E)
                    )
                    IconButton(onClick = onClose, modifier = Modifier.size(36.dp)) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.Gray)
                    }
                }

                // Amount
                OutlinedTextField(
                    value = amount,
                    onValueChange = { amount = it },
                    placeholder = { Text("0", fontSize = 28.sp) },
                    label = { Text("Nominal (Rp)") },
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = if (isIncome) Color(0xFF10B981) else Color(0xFFF43F5E),
                        unfocusedBorderColor = Color(0xFFE2E8F0)
                    )
                )

                // Category select
                Box(modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(
                        onClick = { dropExpanded = true },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFF334155))
                    ) {
                        Text("Kategori: $category", fontWeight = FontWeight.Bold)
                    }
                    DropdownMenu(
                        expanded = dropExpanded,
                        onDismissRequest = { dropExpanded = false }
                    ) {
                        categories.forEach { cat ->
                            DropdownMenuItem(
                                text = { Text(cat) },
                                onClick = {
                                    category = cat
                                    dropExpanded = false
                                }
                            )
                        }
                    }
                }

                // Date
                OutlinedTextField(
                    value = txDate,
                    onValueChange = { txDate = it },
                    label = { Text("Tanggal (YYYY-MM-DD)") },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color(0xFF6366F1),
                        unfocusedBorderColor = Color(0xFFE2E8F0)
                    )
                )

                // Description
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Keterangan") },
                    placeholder = { Text("Cth: Belanja beras") },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color(0xFF6366F1),
                        unfocusedBorderColor = Color(0xFFE2E8F0)
                    )
                )

                // Submit Button
                Button(
                    onClick = {
                        val amountDouble = amount.toDoubleOrNull() ?: 0.0
                        if (amountDouble > 0 && description.isNotBlank()) {
                            onSubmit(amountDouble, category, txDate, description)
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isIncome) Color(0xFF10B981) else Color(0xFFF43F5E)
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp)
                        .height(52.dp)
                ) {
                    Text("Simpan Transaksi", fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
                }
            }
        }
    }
}
