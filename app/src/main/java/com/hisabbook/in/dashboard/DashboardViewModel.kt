package com.hisabbook.`in`.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.hisabbook.`in`.data.Order
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.util.*

data class DashboardUiState(
    val dailyRevenue: Double = 0.0,
    val weeklyRevenue: Double = 0.0,
    val monthlyRevenue: Double = 0.0,
    val recentPendingOrders: List<Order> = emptyList(),
    val dailyRevenueTrend: Map<Date, Double> = emptyMap(),
    val isLoading: Boolean = true
)

class DashboardViewModel : ViewModel() {

    private val auth = FirebaseAuth.getInstance()
    private val firestore = FirebaseFirestore.getInstance()

    private val _uiState = MutableStateFlow(DashboardUiState())
    val uiState: StateFlow<DashboardUiState> = _uiState

    init {
        fetchDashboardData()
    }

    private fun getOrdersCollection() = auth.currentUser?.let { user ->
        firestore.collection("shops").document(user.uid).collection("orders")
    }

    fun fetchDashboardData() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            getOrdersCollection()?.addSnapshotListener { snapshot, _ ->
                snapshot?.let {
                    val orders = it.toObjects(Order::class.java)
                    processOrders(orders)
                }
                _uiState.value = _uiState.value.copy(isLoading = false)
            }
        }
    }

    private fun processOrders(orders: List<Order>) {
        val now = Calendar.getInstance()

        // Daily Revenue
        val startOfDay = now.clone() as Calendar
        startOfDay.set(Calendar.HOUR_OF_DAY, 0)
        val dailyRevenue = orders.filter { it.orderDate?.after(startOfDay.time) ?: false }
                                .sumOf { it.totalAmount }

        // Weekly Revenue
        val startOfWeek = now.clone() as Calendar
        startOfWeek.add(Calendar.DAY_OF_YEAR, -7)
        val weeklyRevenue = orders.filter { it.orderDate?.after(startOfWeek.time) ?: false }
                                 .sumOf { it.totalAmount }

        // Monthly Revenue
        val startOfMonth = now.clone() as Calendar
        startOfMonth.add(Calendar.MONTH, -1)
        val monthlyRevenue = orders.filter { it.orderDate?.after(startOfMonth.time) ?: false }
                                  .sumOf { it.totalAmount }

        // Recent Pending Orders
        val recentPendingOrders = orders.filter { it.orderStatus == "Pending" }
                                        .sortedByDescending { it.orderDate }
                                        .take(5)

        // Daily Revenue Trend (Last 30 days)
        val thirtyDaysAgo = now.clone() as Calendar
        thirtyDaysAgo.add(Calendar.DAY_OF_YEAR, -30)
        val dailyRevenueTrend = orders
            .filter { it.orderDate?.after(thirtyDaysAgo.time) ?: false }
            .groupBy {
                val cal = Calendar.getInstance()
                cal.time = it.orderDate!!
                cal.set(Calendar.HOUR_OF_DAY, 0)
                cal.set(Calendar.MINUTE, 0)
                cal.set(Calendar.SECOND, 0)
                cal.set(Calendar.MILLISECOND, 0)
                cal.time
            }
            .mapValues { entry -> entry.value.sumOf { it.totalAmount } }

        _uiState.value = DashboardUiState(
            dailyRevenue = dailyRevenue,
            weeklyRevenue = weeklyRevenue,
            monthlyRevenue = monthlyRevenue,
            recentPendingOrders = recentPendingOrders,
            dailyRevenueTrend = dailyRevenueTrend,
            isLoading = false
        )
    }
}
