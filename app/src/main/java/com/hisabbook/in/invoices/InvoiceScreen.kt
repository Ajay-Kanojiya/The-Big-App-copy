package com.hisabbook.`in`.invoices

import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import com.hisabbook.`in`.data.Customer
import com.hisabbook.`in`.data.Order
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InvoiceScreen(viewModel: InvoiceViewModel = androidx.lifecycle.viewmodel.compose.viewModel()) {
    val customers by viewModel.customers.collectAsState()
    val invoiceOrders by viewModel.invoiceOrders.collectAsState()
    val totalAmount by viewModel.totalAmount.collectAsState()

    var selectedCustomer by remember { mutableStateOf<Customer?>(null) }
    var customerDropdownExpanded by remember { mutableStateOf(false) }
    var showStartDatePicker by remember { mutableStateOf(false) }
    var showEndDatePicker by remember { mutableStateOf(false) }
    var startDate by remember { mutableStateOf<Date?>(null) }
    var endDate by remember { mutableStateOf<Date?>(null) }
    val dateFormatter = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
    val context = LocalContext.current

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("Generate Invoice", style = MaterialTheme.typography.headlineMedium)
        Spacer(modifier = Modifier.height(16.dp))

        ExposedDropdownMenuBox(
            expanded = customerDropdownExpanded,
            onExpandedChange = { customerDropdownExpanded = !customerDropdownExpanded }
        ) {
            OutlinedTextField(
                value = selectedCustomer?.name ?: "Select a customer",
                onValueChange = {}, readOnly = true, label = { Text("Customer") },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = customerDropdownExpanded) },
                modifier = Modifier.fillMaxWidth().menuAnchor()
            )
            ExposedDropdownMenu(expanded = customerDropdownExpanded, onDismissRequest = { customerDropdownExpanded = false }) {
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

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = startDate?.let { dateFormatter.format(it) } ?: "Start Date",
                onValueChange = {}, readOnly = true, modifier = Modifier.weight(1f),
                trailingIcon = { IconButton(onClick = { showStartDatePicker = true }) { Icon(Icons.Default.DateRange, "Select Start Date") } }
            )
            OutlinedTextField(
                value = endDate?.let { dateFormatter.format(it) } ?: "End Date",
                onValueChange = {}, readOnly = true, modifier = Modifier.weight(1f),
                trailingIcon = { IconButton(onClick = { showEndDatePicker = true }) { Icon(Icons.Default.DateRange, "Select End Date") } }
            )
        }

        if (showStartDatePicker) {
            val datePickerState = rememberDatePickerState()
            DatePickerDialog(
                onDismissRequest = { showStartDatePicker = false },
                confirmButton = {
                    TextButton(onClick = {
                        datePickerState.selectedDateMillis?.let { startDate = Date(it) }
                        showStartDatePicker = false
                    }) { Text("OK") }
                }
            ) { DatePicker(state = datePickerState) }
        }

        if (showEndDatePicker) {
            val datePickerState = rememberDatePickerState()
            DatePickerDialog(
                onDismissRequest = { showEndDatePicker = false },
                confirmButton = {
                    TextButton(onClick = {
                        datePickerState.selectedDateMillis?.let { endDate = Date(it) }
                        showEndDatePicker = false
                    }) { Text("OK") }
                }
            ) { DatePicker(state = datePickerState) }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = {
                if (selectedCustomer != null && startDate != null && endDate != null) {
                    viewModel.generateInvoice(selectedCustomer!!.id, startDate!!, endDate!!)
                }
            },
            enabled = selectedCustomer != null && startDate != null && endDate != null,
            modifier = Modifier.fillMaxWidth()
        ) { Text("Generate Invoice") }

        Spacer(modifier = Modifier.height(16.dp))
        Text("Invoice Details", style = MaterialTheme.typography.titleMedium)
        LazyColumn(modifier = Modifier.weight(1f)) {
            items(invoiceOrders) { order ->
                Text("Order on ${dateFormatter.format(order.orderDate!!)}: ₹${order.totalAmount}")
            }
        }
        Text("Grand Total: ₹$totalAmount", style = MaterialTheme.typography.titleLarge)

        Spacer(modifier = Modifier.weight(1f))

        Button(
            onClick = {
                if (selectedCustomer != null && startDate != null && endDate != null) {
                    val file = PdfGenerator.generateInvoicePdf(context, selectedCustomer!!, invoiceOrders, totalAmount, startDate!!, endDate!!)
                    if (file != null) {
                        val uri = FileProvider.getUriForFile(context, "${context.packageName}.provider", file)
                        val intent = Intent(Intent.ACTION_SEND).apply {
                            type = "application/pdf"
                            putExtra(Intent.EXTRA_STREAM, uri)
                            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                        }
                        context.startActivity(Intent.createChooser(intent, "Share Invoice"))
                    } else {
                        Toast.makeText(context, "Failed to generate PDF", Toast.LENGTH_SHORT).show()
                    }
                }
            },
            enabled = invoiceOrders.isNotEmpty(),
            modifier = Modifier.fillMaxWidth()
        ) { Text("Export as PDF") }
    }
}
