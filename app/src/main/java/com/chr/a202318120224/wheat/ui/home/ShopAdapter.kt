package com.chr.a202318120224.wheat.ui.home

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.chr.a202318120224.wheat.R
import com.chr.a202318120224.wheat.model.Shop

class ShopAdapter(private val shops: List<Shop>) : RecyclerView.Adapter<ShopAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvName: TextView = view.findViewById(R.id.tv_shop_name)
        val tvRating: TextView = view.findViewById(R.id.tv_shop_rating)
        val tvTags: TextView = view.findViewById(R.id.tv_shop_tags)
        val imgThumb: ImageView = view.findViewById(R.id.img_shop)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        // 加载 item 布局
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_shop, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val shop = shops[position]
        holder.tvName.text = shop.name
        holder.tvRating.text = "${shop.rating}分 | ${shop.distance}"
        holder.tvTags.text = shop.tags.joinToString(" ")

        // 使用 Glide 加载图片
        Glide.with(holder.itemView.context)
            .load(shop.img)
            .centerCrop()
            .placeholder(R.drawable.ic_launcher_background) // 占位图
            .into(holder.imgThumb)
    }

    override fun getItemCount() = shops.size
}
