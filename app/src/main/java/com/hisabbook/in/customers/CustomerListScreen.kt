package com.hisabbook.`in`.customers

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
import com.hisabbook.`in`.data.Customer

@Composable
fun CustomerListScreen(viewModel: CustomerViewModel = androidx.lifecycle.viewmodel.compose.viewModel()) {
    val customers by viewModel.customers.collectAsState()
    var showDialog by remember { mutableStateOf<Customer?>(null) }
    var showAddDialog by remember { mutableStateOf(false) }
    var customerToDelete by remember { mutableStateOf<Customer?>(null) }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(onClick = { showAddDialog = true }) {
                Icon(Icons.Default.Add, contentDescription = "Add Customer")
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
                    text = "Manage Customers",
                    style = MaterialTheme.typography.headlineMedium,
                    modifier = Modifier.padding(bottom = 16.dp)
                )
            }
            items(customers) { customer ->
                CustomerListItemRow(
                    customer = customer,
                    onEdit = { showDialog = customer },
                    onDelete = { customerToDelete = customer }
                )
            }
        }

        if (showAddDialog) {
            AddEditCustomerDialog(
                customerToEdit = null,
                onDismiss = { showAddDialog = false },
                onConfirm = { name, phone, address ->
                    viewModel.addCustomer(name, phone, address)
                    showAddDialog = false
                }
            )
        }

        showDialog?.let { customer ->
            AddEditCustomerDialog(
                customerToEdit = customer,
                onDismiss = { showDialog = null },
                onConfirm = { name, phone, address ->
                    viewModel.updateCustomer(customer.copy(name = name, phoneNumber = phone, address = address))
                    showDialog = null
                }
            )
        }

        customerToDelete?.let { customer ->
            AlertDialog(
                onDismissRequest = { customerToDelete = null },
                title = { Text("Delete Customer") },
                text = { Text("Are you sure you want to delete '${customer.name}'?") },
                confirmButton = {
                    Button(onClick = {
                        viewModel.deleteCustomer(customer.id)
                        customerToDelete = null
                    }) {
                        Text("Delete")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { customerToDelete = null }) {
                        Text("Cancel")
                    }
                }
            )
        }
    }
}

@Composable
fun CustomerListItemRow(
    customer: Customer,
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
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = customer.name, style = MaterialTheme.typography.bodyLarge)
                Text(text = customer.phoneNumber, style = MaterialTheme.typography.bodyMedium)
                Text(text = customer.address, style = MaterialTheme.typography.bodySmall)
            }
            Row {
                IconButton(onClick = onEdit) {
                    Icon(Icons.Default.Edit, contentDescription = "Edit Customer")
                }
                IconButton(onClick = onDelete) {
                    Icon(Icons.Default.Delete, contentDescription = "Delete Customer")
                }
            }
        }
    }
}
