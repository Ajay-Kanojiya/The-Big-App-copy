package com.hisabbook.`in`.dashboard

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.patrykandpatrick.vico.compose.axis.horizontal.rememberBottomAxis
import com.patrykandpatrick.vico.compose.axis.vertical.rememberStartAxis
import com.patrykandpatrick.vico.compose.chart.Chart
import com.patrykandpatrick.vico.compose.chart.line.lineChart
import com.patrykandpatrick.vico.core.entry.entryModelOf
import java.text.SimpleDateFormat
import java.util.Locale

@Composable
fun DashboardScreen(viewModel: DashboardViewModel = androidx.lifecycle.viewmodel.compose.viewModel()) {
    val uiState by viewModel.uiState.collectAsState()

    if (uiState.isLoading) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
    } else {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Text("Dashboard", style = MaterialTheme.typography.headlineMedium)
            }

            // Revenue Cards
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    RevenueCard("Today", uiState.dailyRevenue, Modifier.weight(1f))
                    RevenueCard("This Week", uiState.weeklyRevenue, Modifier.weight(1f))
                    RevenueCard("This Month", uiState.monthlyRevenue, Modifier.weight(1f))
                }
            }

            // Revenue Chart
            item {
                if (uiState.dailyRevenueTrend.isNotEmpty()) {
                    val chartModel = entryModelOf(*uiState.dailyRevenueTrend.values.map { it.toFloat() }.toTypedArray())
                    Chart(
                        chart = lineChart(),
                        model = chartModel,
                        startAxis = rememberStartAxis(),
                        bottomAxis = rememberBottomAxis(),
                    )
                }
            }

            // Recent Pending Orders
            item {
                Text("Recent Pending Orders", style = MaterialTheme.typography.titleLarge)
            }
            items(uiState.recentPendingOrders) { order ->
                val dateFormatter = SimpleDateFormat("dd MMM, yyyy", Locale.getDefault())
                Text("Order from ${dateFormatter.format(order.orderDate!!)} - ₹${order.totalAmount}")
            }
        }
    }
}

@Composable
fun RevenueCard(title: String, amount: Double, modifier: Modifier = Modifier) {
    Card(modifier = modifier) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = title, style = MaterialTheme.typography.labelMedium)
            Text(text = "₹${"%.2f".format(amount)}", style = MaterialTheme.typography.titleLarge)
        }
    }
}
