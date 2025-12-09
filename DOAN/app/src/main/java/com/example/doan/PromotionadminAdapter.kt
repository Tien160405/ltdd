package com.example.doan

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class PromotionadminAdapter(
    private var promotionList: MutableList<Promotion>,
    private val onEdit: (Promotion) -> Unit,
    private val onDelete: (Promotion) -> Unit
) : RecyclerView.Adapter<PromotionadminAdapter.PromotionViewHolder>() {

    class PromotionViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val txtTitle: TextView = view.findViewById(R.id.txtPromotionTitle)
        val txtDate: TextView = view.findViewById(R.id.txtPromotionDate)
        val txtLocation: TextView = view.findViewById(R.id.txtPromotionLocation)
        val btnEdit: Button = view.findViewById(R.id.btnEditPromotion)
        val btnDelete: Button = view.findViewById(R.id.btnDeletePromotion)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PromotionViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_promotion_admin, parent, false)
        return PromotionViewHolder(view)
    }

    @SuppressLint("SetTextI18n")
    override fun onBindViewHolder(holder: PromotionViewHolder, position: Int) {
        val promotion = promotionList[position]
        holder.txtTitle.text = promotion.title
        holder.txtDate.text = "Thời gian khuyến mãi: ${promotion.date}"
        holder.txtLocation.text = "Địa điểm: ${promotion.location}"

        holder.btnEdit.setOnClickListener { onEdit(promotion) }
        holder.btnDelete.setOnClickListener { onDelete(promotion) }
    }

    override fun getItemCount(): Int = promotionList.size

    fun updateList(newList: MutableList<Promotion>) {
        promotionList = newList
        notifyDataSetChanged()
    }
}
