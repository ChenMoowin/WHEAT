package com.chr.a202318120224.wheat.ui.diary

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.chr.a202318120224.wheat.R
import com.chr.a202318120224.wheat.model.Diary

class DiaryAdapter(private val diaries: List<Diary>) : RecyclerView.Adapter<DiaryAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvDate: TextView = view.findViewById(R.id.tv_diary_date)
        val tvContent: TextView = view.findViewById(R.id.tv_diary_content)
        val tvShop: TextView = view.findViewById(R.id.tv_diary_shop)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_diary, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val diary = diaries[position]
        holder.tvDate.text = diary.date
        holder.tvContent.text = diary.content
        holder.tvShop.text = "@ ${diary.shopName}"
    }

    override fun getItemCount() = diaries.size
}
