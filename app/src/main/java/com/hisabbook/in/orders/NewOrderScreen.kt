package com.hisabbook.`in`.orders

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.hisabbook.`in`.data.Customer
import com.hisabbook.`in`.data.OrderItem
import com.hisabbook.`in`.data.PriceListItem

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NewOrderScreen(
    viewModel: NewOrderViewModel = androidx.lifecycle.viewmodel.compose.viewModel(),
    onOrderSaved: () -> Unit
) {
    val customers by viewModel.customers.collectAsState()
    val priceList by viewModel.priceList.collectAsState()
    val saveState by viewModel.saveState.collectAsState()

    var selectedCustomer by remember { mutableStateOf<Customer?>(null) }
    var orderItems by remember { mutableStateOf<List<OrderItem>>(emptyList()) }
    var showAddItemDialog by remember { mutableStateOf(false) }
    var customerDropdownExpanded by remember { mutableStateOf(false) }
    val context = LocalContext.current

    LaunchedEffect(saveState) {
        when (val state = saveState) {
            is SaveState.Success -> {
                Toast.makeText(context, "Order saved successfully!", Toast.LENGTH_SHORT).show()
                viewModel.resetSaveState()
                onOrderSaved()
            }
            is SaveState.Error -> {
                Toast.makeText(context, "Error: ${state.message}", Toast.LENGTH_LONG).show()
                viewModel.resetSaveState()
            }
            else -> {}
        }
    }

    Scaffold { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            Text("Create New Order", style = MaterialTheme.typography.headlineMedium)
            Spacer(modifier = Modifier.height(16.dp))

            ExposedDropdownMenuBox(
                expanded = customerDropdownExpanded,
                onExpandedChange = { customerDropdownExpanded = !customerDropdownExpanded }
            ) {
                OutlinedTextField(
                    value = selectedCustomer?.name ?: "Select a customer",
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Customer") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = customerDropdownExpanded) },
                    modifier = Modifier.fillMaxWidth().menuAnchor()
                )
                ExposedDropdownMenu(
                    expanded = customerDropdownExpanded,
                    onDismissRequest = { customerDropdownExpanded = false }
                ) {
                    customers.forEach { customer ->
                        DropdownMenuItem(
                            text = { Text(customer.name) },
                            onClick = {
                                selectedCustomer = customer
                                customerDropdownExpanded = false
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            Text("Items", style = MaterialTheme.typography.titleMedium)
            LazyColumn(modifier = Modifier.weight(1f)) {
                items(orderItems) { item ->
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("${item.itemName} x ${item.quantity}")
                        Text("₹${item.pricePerItem * item.quantity}")
                        IconButton(onClick = { orderItems = orderItems - item }) {
                            Icon(Icons.Default.Delete, contentDescription = "Remove Item")
                        }
                    }
                }
            }

            Button(
                onClick = { showAddItemDialog = true },
                enabled = selectedCustomer != null,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.Add, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Add Item")
            }

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = {
                    selectedCustomer?.let {
                        viewModel.saveOrder(it.id, orderItems)
                    }
                },
                enabled = selectedCustomer != null && orderItems.isNotEmpty() && saveState != SaveState.Saving,
                modifier = Modifier.fillMaxWidth()
            ) {
                if (saveState == SaveState.Saving) {
                    CircularProgressIndicator(modifier = Modifier.size(24.dp), color = MaterialTheme.colorScheme.onPrimary)
                } else {
                    Text("Save Order")
                }
            }
        }

        if (showAddItemDialog) {
            AddItemDialog(
                priceList = priceList,
                onDismiss = { showAddItemDialog = false },
                onConfirm = { item, quantity ->
                    val newOrderItem = OrderItem(
                        itemName = item.itemName,
                        quantity = quantity,
                        pricePerItem = item.price
                    )
                    orderItems = orderItems + newOrderItem
                    showAddItemDialog = false
                }
            )
        }
    }
}
