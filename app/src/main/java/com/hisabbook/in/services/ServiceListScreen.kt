package com.hisabbook.`in`.services

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.hisabbook.`in`.data.PriceListItem

@Composable
fun ServiceListScreen(viewModel: ServiceViewModel = androidx.lifecycle.viewmodel.compose.viewModel()) {
    val services by viewModel.services.collectAsState()
    var showDialog by remember { mutableStateOf<PriceListItem?>(null) }
    var showAddDialog by remember { mutableStateOf(false) }
    var serviceToDelete by remember { mutableStateOf<PriceListItem?>(null) }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(onClick = { showAddDialog = true }) {
                Icon(Icons.Default.Add, contentDescription = "Add Service")
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                Text(
                    text = "Manage Services",
                    style = MaterialTheme.typography.headlineMedium,
                    modifier = Modifier.padding(bottom = 16.dp)
                )
            }
            items(services) { service ->
                ServiceListItemRow(
                    service = service,
                    onEdit = { showDialog = service },
                    onDelete = { serviceToDelete = service }
                )
            }
        }

        if (showAddDialog) {
            AddEditServiceDialog(
                serviceToEdit = null,
                onDismiss = { showAddDialog = false },
                onConfirm = { name, price ->
                    viewModel.addService(name, price)
                    showAddDialog = false
                }
            )
        }

        showDialog?.let { service ->
            AddEditServiceDialog(
                serviceToEdit = service,
                onDismiss = { showDialog = null },
                onConfirm = { name, price ->
                    viewModel.updateService(service.copy(itemName = name, price = price))
                    showDialog = null
                }
            )
        }

        serviceToDelete?.let { service ->
            AlertDialog(
                onDismissRequest = { serviceToDelete = null },
                title = { Text("Delete Service") },
                text = { Text("Are you sure you want to delete '${service.itemName}'?") },
                confirmButton = {
                    Button(onClick = {
                        viewModel.deleteService(service.id)
                        serviceToDelete = null
                    }) {
                        Text("Delete")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { serviceToDelete = null }) {
                        Text("Cancel")
                    }
                }
            )
        }
    }
}

@Composable
fun ServiceListItemRow(
    service: PriceListItem,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = service.itemName, style = MaterialTheme.typography.bodyLarge)
            Text(text = "₹${service.price}", style = MaterialTheme.typography.bodyLarge)
            Row {
                IconButton(onClick = onEdit) {
                    Icon(Icons.Default.Edit, contentDescription = "Edit Service")
                }
                IconButton(onClick = onDelete) {
                    Icon(Icons.Default.Delete, contentDescription = "Delete Service")
                }
            }
        }
    }
}
