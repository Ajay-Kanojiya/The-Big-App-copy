package com.hisabbook.`in`.invoices

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.hisabbook.`in`.data.Customer
import com.hisabbook.`in`.data.Order
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.util.Date

class InvoiceViewModel : ViewModel() {

    private val auth = FirebaseAuth.getInstance()
    private val firestore = FirebaseFirestore.getInstance()

    private val _customers = MutableStateFlow<List<Customer>>(emptyList())
    val customers: StateFlow<List<Customer>> = _customers

    private val _invoiceOrders = MutableStateFlow<List<Order>>(emptyList())
    val invoiceOrders: StateFlow<List<Order>> = _invoiceOrders

    private val _totalAmount = MutableStateFlow(0.0)
    val totalAmount: StateFlow<Double> = _totalAmount

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    init {
        fetchCustomers()
    }

    private fun getRootCollection() = auth.currentUser?.let { user ->
        firestore.collection("shops").document(user.uid)
    }

    private fun fetchCustomers() {
        viewModelScope.launch {
            try {
                getRootCollection()?.collection("customers")?.addSnapshotListener { snapshot, _ ->
                    snapshot?.let {
                        _customers.value = it.toObjects(Customer::class.java)
                    }
                }
            } catch (e: Exception) {
                _error.value = "Failed to fetch customers: ${e.message}"
            }
        }
    }

    fun generateInvoice(customerId: String, startDate: Date, endDate: Date) {
        viewModelScope.launch {
            try {
                val collection = getRootCollection()?.collection("orders")
                if (collection != null) {
                    val query = collection
                        .whereEqualTo("customerId", customerId)
                        .whereGreaterThanOrEqualTo("orderDate", startDate)
                        .whereLessThanOrEqualTo("orderDate", endDate)
                        .orderBy("orderDate", Query.Direction.ASCENDING)

                    val result = query.get().await()
                    val orders = result.toObjects(Order::class.java)
                    _invoiceOrders.value = orders
                    _totalAmount.value = orders.sumOf { it.totalAmount }
                } else {
                    _error.value = "User not authenticated."
                }
            } catch (e: Exception) {
                _error.value = "Failed to generate invoice: ${e.message}"
            }
        }
    }
}
