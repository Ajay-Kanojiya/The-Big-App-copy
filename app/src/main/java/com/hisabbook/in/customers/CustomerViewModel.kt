package com.hisabbook.`in`.customers

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.hisabbook.`in`.data.Customer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class CustomerViewModel : ViewModel() {

    private val auth = FirebaseAuth.getInstance()
    private val firestore = FirebaseFirestore.getInstance()

    private val _customers = MutableStateFlow<List<Customer>>(emptyList())
    val customers: StateFlow<List<Customer>> = _customers

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    init {
        fetchCustomers()
    }

    private fun getCustomersCollection() = auth.currentUser?.let { user ->
        firestore.collection("shops").document(user.uid).collection("customers")
    }

    fun fetchCustomers() {
        viewModelScope.launch {
            try {
                val collection = getCustomersCollection()
                if (collection != null) {
                    collection.addSnapshotListener { snapshot, e ->
                        if (e != null) {
                            _error.value = "Failed to listen for customer changes: ${e.message}"
                            return@addSnapshotListener
                        }
                        if (snapshot != null) {
                            _customers.value = snapshot.toObjects(Customer::class.java)
                        }
                    }
                } else {
                    _error.value = "User not authenticated."
                }
            } catch (e: Exception) {
                _error.value = "Failed to fetch customers: ${e.message}"
            }
        }
    }

    fun addCustomer(name: String, phone: String, address: String) {
        viewModelScope.launch {
            try {
                val collection = getCustomersCollection()
                if (collection != null) {
                    val newCustomer = Customer(name = name, phoneNumber = phone, address = address)
                    collection.add(newCustomer).await()
                } else {
                    _error.value = "User not authenticated. Cannot add customer."
                }
            } catch (e: Exception) {
                _error.value = "Failed to add customer: ${e.message}"
            }
        }
    }

    fun updateCustomer(customer: Customer) {
        viewModelScope.launch {
            try {
                val collection = getCustomersCollection()
                if (collection != null) {
                    collection.document(customer.id).set(customer).await()
                } else {
                    _error.value = "User not authenticated. Cannot update customer."
                }
            } catch (e: Exception) {
                _error.value = "Failed to update customer: ${e.message}"
            }
        }
    }

    fun deleteCustomer(customerId: String) {
        viewModelScope.launch {
            try {
                val collection = getCustomersCollection()
                if (collection != null) {
                    collection.document(customerId).delete().await()
                } else {
                    _error.value = "User not authenticated. Cannot delete customer."
                }
            } catch (e: Exception) {
                _error.value = "Failed to delete customer: ${e.message}"
            }
        }
    }
}
