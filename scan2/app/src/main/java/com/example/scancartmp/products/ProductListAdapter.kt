package com.example.scancartmp.products

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.scancartmp.databinding.ItemProductBinding
import com.example.scancartmp.model.Product

class ProductListAdapter(
    private val products: List<Product>,
    private val onEdit: (Product) -> Unit,
    private val onDelete: (Product) -> Unit
) : RecyclerView.Adapter<ProductListAdapter.ViewHolder>() {

    inner class ViewHolder(val binding: ItemProductBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return ViewHolder(
            ItemProductBinding.inflate(
                LayoutInflater.from(parent.context),
                parent,
                false
            )
        )
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val p = products[position]

        holder.binding.txtName.text = p.name
        holder.binding.txtPrice.text = "$${p.price}"
        holder.binding.txtBarcode.text = p.barcode
        holder.binding.txtStock.text = "Stock: ${p.stock}"

        holder.binding.btnEdit.setOnClickListener { onEdit(p) }
        holder.binding.btnDelete.setOnClickListener { onDelete(p) }
    }

    override fun getItemCount(): Int = products.size
}
