package com.hisabbook.`in`.invoices

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.storage.FirebaseStorage
import com.hisabbook.`in`.data.Customer
import com.hisabbook.`in`.data.Invoice
import com.hisabbook.`in`.data.Order
import kotlinx.coroutines.tasks.await
import java.io.File
import java.util.Calendar
import java.util.Date

class InvoiceWorker(
    appContext: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        val auth = FirebaseAuth.getInstance()
        val firestore = FirebaseFirestore.getInstance()
        val userId = auth.currentUser?.uid ?: return Result.failure()

        return try {
            val customers = fetchCustomers(firestore, userId)
            val (startOfMonth, endOfMonth) = getMonthDateRange()

            for (customer in customers) {
                val orders = fetchOrdersForCustomer(firestore, userId, customer.id, startOfMonth, endOfMonth)
                if (orders.isNotEmpty()) {
                    val totalAmount = orders.sumOf { it.totalAmount }

                    // Generate PDF (and save to cache)
                    val pdfFile = PdfGenerator.generateInvoicePdf(
                        applicationContext,
                        customer,
                        orders,
                        totalAmount,
                        startOfMonth,
                        endOfMonth
                    )

                    if (pdfFile != null) {
                        val downloadUrl = uploadPdfToStorage(pdfFile, userId)
                        if (downloadUrl != null) {
                            saveInvoiceToFirestore(
                                firestore,
                                userId,
                                customer.id,
                                startOfMonth,
                                endOfMonth,
                                totalAmount,
                                downloadUrl
                            )
                        }
                    }
                }
            }
            Result.success()
        } catch (e: Exception) {
            Result.failure()
        }
    }

    private suspend fun uploadPdfToStorage(file: File, userId: String): String? {
        return try {
            val storageRef = FirebaseStorage.getInstance().reference
            val invoiceRef = storageRef.child("invoices/$userId/${file.name}")
            invoiceRef.putFile(android.net.Uri.fromFile(file)).await()
            invoiceRef.downloadUrl.await().toString()
        } catch (e: Exception) {
            null
        }
    }

    private suspend fun saveInvoiceToFirestore(
        firestore: FirebaseFirestore,
        userId: String,
        customerId: String,
        startDate: Date,
        endDate: Date,
        totalAmount: Double,
        storageUrl: String
    ) {
        val newInvoice = Invoice(
            customerId = customerId,
            startDate = startDate,
            endDate = endDate,
            totalAmount = totalAmount,
            storageUrl = storageUrl
        )
        firestore.collection("shops").document(userId).collection("invoices").add(newInvoice).await()
    }

    private suspend fun fetchCustomers(firestore: FirebaseFirestore, userId: String): List<Customer> {
        val result = firestore.collection("shops").document(userId).collection("customers").get().await()
        return result.toObjects(Customer::class.java)
    }

    private suspend fun fetchOrdersForCustomer(
        firestore: FirebaseFirestore,
        userId: String,
        customerId: String,
        startDate: Date,
        endDate: Date
    ): List<Order> {
        val result = firestore.collection("shops").document(userId).collection("orders")
            .whereEqualTo("customerId", customerId)
            .whereGreaterThanOrEqualTo("orderDate", startDate)
            .whereLessThanOrEqualTo("orderDate", endDate)
            .get().await()
        return result.toObjects(Order::class.java)
    }

    private fun getMonthDateRange(): Pair<Date, Date> {
        val calendar = Calendar.getInstance()
        calendar.set(Calendar.DAY_OF_MONTH, 1)
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        val startOfMonth = calendar.time

        calendar.add(Calendar.MONTH, 1)
        calendar.add(Calendar.DAY_OF_MONTH, -1)
        calendar.set(Calendar.HOUR_OF_DAY, 23)
        calendar.set(Calendar.MINUTE, 59)
        calendar.set(Calendar.SECOND, 59)
        val endOfMonth = calendar.time

        return Pair(startOfMonth, endOfMonth)
    }
}
