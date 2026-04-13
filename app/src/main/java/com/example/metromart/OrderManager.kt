package com.example.metromart

import java.text.SimpleDateFormat
import java.util.*

object OrderManager {

    data class OrderItem(
        val name: String,
        val emoji: String,
        val price: Double,
        val quantity: Int
    )

    data class Order(
        val orderNumber: String,
        val date: String,
        val items: List<OrderItem>,
        val subtotal: Double,
        val deliveryFee: Double,
        val total: Double,
        val address: String,
        val paymentMethod: String,
        var status: String = "Pending"
    )

    private val orders = mutableListOf<Order>()

    fun addOrder(
        items: List<CartManager.CartItem>,
        address: String,
        paymentMethod: String,
        total: Double
    ): String {
        val orderNumber = "MM-${(100000..999999).random()}"
        val date = SimpleDateFormat("MMM dd, yyyy • hh:mm a", Locale.getDefault())
            .format(Date())

        val orderItems = items.map {
            OrderItem(it.name, it.emoji, it.price, it.quantity)
        }

        val subtotal = items.sumOf { it.price * it.quantity }

        orders.add(
            Order(
                orderNumber  = orderNumber,
                date         = date,
                items        = orderItems,
                subtotal     = subtotal,
                deliveryFee  = 49.0,
                total        = total,
                address      = address,
                paymentMethod = paymentMethod,
                status       = "Pending"
            )
        )
        return orderNumber
    }

    fun getOrders(): List<Order> = orders.toList().reversed() // newest first

    fun isEmpty(): Boolean = orders.isEmpty()

    fun updateStatus(orderNumber: String, status: String) {
        orders.find { it.orderNumber == orderNumber }?.status = status
    }
}