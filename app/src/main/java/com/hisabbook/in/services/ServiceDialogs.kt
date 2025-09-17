package com.hisabbook.`in`.services

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.hisabbook.`in`.data.PriceListItem

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditServiceDialog(
    serviceToEdit: PriceListItem?,
    onDismiss: () -> Unit,
    onConfirm: (String, Double) -> Unit
) {
    var itemName by remember { mutableStateOf(serviceToEdit?.itemName ?: "") }
    var itemPrice by remember { mutableStateOf(serviceToEdit?.price?.toString() ?: "") }
    var isError by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = if (serviceToEdit == null) "Add Service" else "Edit Service") },
        text = {
            Column {
                OutlinedTextField(
                    value = itemName,
                    onValueChange = { itemName = it },
                    label = { Text("Service Name") },
                    isError = itemName.isBlank() && isError
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = itemPrice,
                    onValueChange = { itemPrice = it },
                    label = { Text("Price") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    isError = itemPrice.toDoubleOrNull() == null && isError
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val price = itemPrice.toDoubleOrNull()
                    if (itemName.isNotBlank() && price != null) {
                        onConfirm(itemName, price)
                    } else {
                        isError = true
                    }
                }
            ) {
                Text("Confirm")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
