package com.hisabbook.`in`.invoices

import android.content.Context
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import com.hisabbook.`in`.data.Customer
import com.hisabbook.`in`.data.Order
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object PdfGenerator {

    private const val PAGE_WIDTH = 595
    private const val PAGE_HEIGHT = 842

    fun generateInvoicePdf(
        context: Context,
        customer: Customer,
        orders: List<Order>,
        totalAmount: Double,
        startDate: Date,
        endDate: Date
    ): File? {
        val document = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, 1).create()
        val page = document.startPage(pageInfo)
        val canvas = page.canvas

        val titlePaint = Paint().apply {
            textSize = 20f
            isFakeBoldText = true
        }
        val textPaint = Paint().apply {
            textSize = 12f
        }

        var yPos = 40f

        // Header
        canvas.drawText("Invoice", (PAGE_WIDTH / 2f) - 30, yPos, titlePaint)
        yPos += 40f

        // Customer Details
        canvas.drawText("Customer: ${customer.name}", 20f, yPos, textPaint)
        yPos += 20f
        canvas.drawText("Phone: ${customer.phoneNumber}", 20f, yPos, textPaint)
        yPos += 20f
        val dateFormatter = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
        canvas.drawText("Period: ${dateFormatter.format(startDate)} - ${dateFormatter.format(endDate)}", 20f, yPos, textPaint)
        yPos += 40f

        // Table Header
        canvas.drawText("Date", 20f, yPos, textPaint.apply { isFakeBoldText = true })
        canvas.drawText("Items", 150f, yPos, textPaint)
        canvas.drawText("Amount", (PAGE_WIDTH - 80f), yPos, textPaint)
        yPos += 20f
        canvas.drawLine(20f, yPos, (PAGE_WIDTH - 20f), yPos, textPaint)
        yPos += 20f

        // Table Rows
        orders.forEach { order ->
            canvas.drawText(dateFormatter.format(order.orderDate ?: Date()), 20f, yPos, textPaint)

            var itemYPos = yPos
            order.items.forEach { item ->
                canvas.drawText("${item.itemName} x ${item.quantity}", 150f, itemYPos, textPaint)
                itemYPos += 15f
            }

            canvas.drawText("₹${order.totalAmount}", (PAGE_WIDTH - 80f), yPos, textPaint)
            yPos = itemYPos + 10f
        }

        canvas.drawLine(20f, yPos, (PAGE_WIDTH - 20f), yPos, textPaint)
        yPos += 20f

        // Grand Total
        canvas.drawText("Grand Total: ₹$totalAmount", (PAGE_WIDTH - 150f), yPos, titlePaint)

        document.finishPage(page)

        return try {
            val file = File(context.cacheDir, "invoice_${customer.name}_${System.currentTimeMillis()}.pdf")
            val fos = FileOutputStream(file)
            document.writeTo(fos)
            document.close()
            fos.close()
            file
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
}
