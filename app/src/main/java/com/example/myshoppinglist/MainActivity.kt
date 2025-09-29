package com.example.myshoppinglist

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class MainActivity : AppCompatActivity() {

    private lateinit var productEditText: EditText
    private lateinit var quantityEditText: EditText
    private lateinit var priceEditText: EditText
    private lateinit var addButton: Button
    private lateinit var totalTextView: TextView
    private lateinit var shoppingListRecyclerView: RecyclerView
    private lateinit var productAdapter: ProductAdapter
    private val productList = mutableListOf<Product>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        productEditText = findViewById(R.id.product)
        quantityEditText = findViewById(R.id.quantity)
        priceEditText = findViewById(R.id.price)
        addButton = findViewById(R.id.add)
        totalTextView = findViewById(R.id.total)
        shoppingListRecyclerView = findViewById(R.id.shopping_list)

        productAdapter = ProductAdapter(productList) { product ->
            removeProduct(product)
        }

        shoppingListRecyclerView.adapter = productAdapter
        shoppingListRecyclerView.layoutManager = LinearLayoutManager(this)

        addButton.setOnClickListener {
            addProduct()
        }

        loadProducts()
        updateTotal()
    }

    private fun addProduct() {
        val name = productEditText.text.toString()
        val quantityStr = quantityEditText.text.toString()
        val priceStr = priceEditText.text.toString()

        if (name.isBlank()) {
            Toast.makeText(this, "Please, write a product name!", Toast.LENGTH_SHORT).show()
            return
        }

        val quantity = quantityStr.toIntOrNull() ?: 1
        val price = priceStr.toDoubleOrNull() ?: 1.0

        val product = Product(name, quantity, price)
        productList.add(product)
        productAdapter.notifyItemInserted(productList.size - 1)

        clearInputs()
        updateTotal()
        saveProducts()
    }

    private fun removeProduct(product: Product) {
        val position = productList.indexOf(product)
        if (position != -1) {
            productList.removeAt(position)
            productAdapter.notifyItemRemoved(position)
            updateTotal()
            saveProducts()
        }
    }

    private fun clearInputs() {
        productEditText.text.clear()
        quantityEditText.setText("1")
        priceEditText.setText("1")
        productEditText.requestFocus()
    }

    private fun updateTotal() {
        val total = productList.sumOf { it.quantity * it.price }
        totalTextView.text = "Total: $${"%.2f".format(total)}"
    }

    private fun saveProducts() {
        val sharedPreferences = getSharedPreferences("shopping_list_prefs", MODE_PRIVATE)
        val editor = sharedPreferences.edit()
        val gson = Gson()
        val json = gson.toJson(productList)
        editor.putString("products", json)
        editor.apply()
    }

    private fun loadProducts() {
        val sharedPreferences = getSharedPreferences("shopping_list_prefs", MODE_PRIVATE)
        val gson = Gson()
        val json = sharedPreferences.getString("products", null)
        val type = object : TypeToken<MutableList<Product>>() {}.type
        val savedProducts: MutableList<Product>? = gson.fromJson(json, type)

        if (savedProducts != null) {
            productList.addAll(savedProducts)
            productAdapter.notifyDataSetChanged()
        }
    }
}
