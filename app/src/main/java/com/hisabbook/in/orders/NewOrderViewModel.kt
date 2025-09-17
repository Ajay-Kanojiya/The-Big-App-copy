package com.hisabbook.`in`.orders

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.hisabbook.`in`.data.Customer
import com.hisabbook.`in`.data.Order
import com.hisabbook.`in`.data.OrderItem
import com.hisabbook.`in`.data.PriceListItem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

sealed class SaveState {
    object Idle : SaveState()
    object Saving : SaveState()
    object Success : SaveState()
    data class Error(val message: String) : SaveState()
}

class NewOrderViewModel : ViewModel() {

    private val auth = FirebaseAuth.getInstance()
    private val firestore = FirebaseFirestore.getInstance()

    private val _customers = MutableStateFlow<List<Customer>>(emptyList())
    val customers: StateFlow<List<Customer>> = _customers

    private val _priceList = MutableStateFlow<List<PriceListItem>>(emptyList())
    val priceList: StateFlow<List<PriceListItem>> = _priceList

    private val _saveState = MutableStateFlow<SaveState>(SaveState.Idle)
    val saveState: StateFlow<SaveState> = _saveState

    init {
        fetchCustomers()
        fetchPriceList()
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
                // Handle error
            }
        }
    }

    private fun fetchPriceList() {
        viewModelScope.launch {
            try {
                getRootCollection()?.collection("priceList")?.addSnapshotListener { snapshot, _ ->
                    snapshot?.let {
                        _priceList.value = it.toObjects(PriceListItem::class.java)
                    }
                }
            } catch (e: Exception) {
                // Handle error
            }
        }
    }

    fun saveOrder(customerId: String, items: List<OrderItem>) {
        _saveState.value = SaveState.Saving
        viewModelScope.launch {
            try {
                val collection = getRootCollection()?.collection("orders")
                if (collection != null) {
                    val totalAmount = items.sumOf { it.pricePerItem * it.quantity }
                    val newOrder = Order(
                        customerId = customerId,
                        items = items,
                        totalAmount = totalAmount,
                        orderStatus = "Pending"
                    )
                    collection.add(newOrder).await()
                    _saveState.value = SaveState.Success
                } else {
                    _saveState.value = SaveState.Error("User not authenticated.")
                }
            } catch (e: Exception) {
                _saveState.value = SaveState.Error("Failed to save order: ${e.message}")
            }
        }
    }

    fun resetSaveState() {
        _saveState.value = SaveState.Idle
    }
}
