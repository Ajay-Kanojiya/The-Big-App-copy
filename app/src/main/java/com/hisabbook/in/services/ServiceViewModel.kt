package com.hisabbook.`in`.services

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.hisabbook.`in`.data.PriceListItem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class ServiceViewModel : ViewModel() {

    private val auth = FirebaseAuth.getInstance()
    private val firestore = FirebaseFirestore.getInstance()

    private val _services = MutableStateFlow<List<PriceListItem>>(emptyList())
    val services: StateFlow<List<PriceListItem>> = _services

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    init {
        fetchServices()
    }

    private fun getPriceListCollection() = auth.currentUser?.let { user ->
        firestore.collection("shops").document(user.uid).collection("priceList")
    }

    fun fetchServices() {
        viewModelScope.launch {
            try {
                val collection = getPriceListCollection()
                if (collection != null) {
                    collection.addSnapshotListener { snapshot, e ->
                        if (e != null) {
                            _error.value = "Failed to listen for service changes: ${e.message}"
                            return@addSnapshotListener
                        }
                        if (snapshot != null) {
                            _services.value = snapshot.toObjects(PriceListItem::class.java)
                        }
                    }
                } else {
                    _error.value = "User not authenticated."
                }
            } catch (e: Exception) {
                _error.value = "Failed to fetch services: ${e.message}"
            }
        }
    }

    fun addService(itemName: String, price: Double) {
        viewModelScope.launch {
            try {
                val collection = getPriceListCollection()
                if (collection != null) {
                    val newItem = PriceListItem(itemName = itemName, price = price)
                    collection.add(newItem).await()
                } else {
                    _error.value = "User not authenticated. Cannot add service."
                }
            } catch (e: Exception) {
                _error.value = "Failed to add service: ${e.message}"
            }
        }
    }

    fun updateService(service: PriceListItem) {
        viewModelScope.launch {
            try {
                val collection = getPriceListCollection()
                if (collection != null) {
                    collection.document(service.id).set(service).await()
                } else {
                    _error.value = "User not authenticated. Cannot update service."
                }
            } catch (e: Exception) {
                _error.value = "Failed to update service: ${e.message}"
            }
        }
    }

    fun deleteService(serviceId: String) {
        viewModelScope.launch {
            try {
                val collection = getPriceListCollection()
                if (collection != null) {
                    collection.document(serviceId).delete().await()
                } else {
                    _error.value = "User not authenticated. Cannot delete service."
                }
            } catch (e: Exception) {
                _error.value = "Failed to delete service: ${e.message}"
            }
        }
    }
}
