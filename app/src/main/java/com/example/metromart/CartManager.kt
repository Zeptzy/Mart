package com.example.metromart

object CartManager {

    data class CartItem(
        val name: String,
        val price: Double,
        val emoji: String,
        val store: String,
        var quantity: Int = 1
    )

    private val items = mutableListOf<CartItem>()

    fun addItem(product: Product) {
        val existing = items.find { it.name == product.name }
        if (existing != null) {
            existing.quantity++
        } else {
            val price = product.price.replace("₱", "").replace(",", "").toDoubleOrNull() ?: 0.0
            items.add(CartItem(product.name, price, product.emoji, product.store))
        }
    }

    fun removeItem(name: String) {
        items.removeAll { it.name == name }
    }

    fun updateQuantity(name: String, quantity: Int) {
        val item = items.find { it.name == name }
        if (item != null) {
            if (quantity <= 0) removeItem(name)
            else item.quantity = quantity
        }
    }

    fun getItems(): List<CartItem> = items.toList()

    fun getCount(): Int = items.sumOf { it.quantity }

    fun getTotal(): Double = items.sumOf { it.price * it.quantity }

    fun clear() = items.clear()

    fun isEmpty(): Boolean = items.isEmpty()
}