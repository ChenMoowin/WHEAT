package com.chr.a202318120224.wheat.ui.diary

import android.app.AlertDialog
import android.content.Context
import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.chr.a202318120224.wheat.R
import com.chr.a202318120224.wheat.model.Diary
import com.chr.a202318120224.wheat.utils.MockData
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.android.material.snackbar.Snackbar
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class DiaryFragment : Fragment(R.layout.fragment_diary) {

    private val diaryList = ArrayList<Diary>()
    private lateinit var adapter: DiaryAdapter
    private val gson = Gson() // 用于保存数据的工具

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // 1. 先尝试从手机存储里加载数据
        loadFromStorage()

        val recyclerView = view.findViewById<RecyclerView>(R.id.recycler_view_diary)
        // 简单判空
        if (recyclerView == null) return

        adapter = DiaryAdapter(diaryList)
        recyclerView.layoutManager = LinearLayoutManager(context)
        recyclerView.adapter = adapter

        // --- 左滑删除 ---
        val swipeHandler = object : ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT) {
            override fun onMove(r: RecyclerView, v: RecyclerView.ViewHolder, t: RecyclerView.ViewHolder) = false

            override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) {
                val position = viewHolder.adapterPosition
                val deletedItem = diaryList[position]

                // 删除并刷新界面
                diaryList.removeAt(position)
                adapter.notifyItemRemoved(position)

                // ⚠️ 关键：删除后立即保存到存储
                saveToStorage()

                // 撤销功能
                Snackbar.make(view, "已删除日记", Snackbar.LENGTH_LONG)
                    .setAction("撤销") {
                        diaryList.add(position, deletedItem)
                        adapter.notifyItemInserted(position)
                        saveToStorage() // 撤销回来也要保存
                    }.show()
            }
        }
        ItemTouchHelper(swipeHandler).attachToRecyclerView(recyclerView)

        // --- 新增日记 ---
        view.findViewById<FloatingActionButton>(R.id.fab_add_diary)?.setOnClickListener {
            showAddDiaryDialog()
        }
    }

    private fun showAddDiaryDialog() {
        val context = requireContext()
        val layout = LinearLayout(context)
        layout.orientation = LinearLayout.VERTICAL
        layout.setPadding(50, 40, 50, 10)

        val etShop = EditText(context)
        etShop.hint = "吃了哪家店？"
        layout.addView(etShop)

        val etContent = EditText(context)
        etContent.hint = "评价一下..."
        layout.addView(etContent)

        AlertDialog.Builder(context)
            .setTitle("写日记")
            .setView(layout)
            .setPositiveButton("保存") { _, _ ->
                val shop = etShop.text.toString()
                val content = etContent.text.toString()
                if (shop.isNotEmpty() && content.isNotEmpty()) {
                    val today = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())

                    // 添加到列表
                    diaryList.add(0, Diary(today, content, shop))
                    adapter.notifyItemInserted(0)
                    view?.findViewById<RecyclerView>(R.id.recycler_view_diary)?.scrollToPosition(0)

                    // ⚠️ 关键：添加后立即保存到存储
                    saveToStorage()
                } else {
                    Toast.makeText(context, "请填写完整", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("取消", null)
            .show()
    }

    // --- 💾 保存数据到手机 ---
    private fun saveToStorage() {
        // 使用 SharedPreferences 存储
        val prefs = requireContext().getSharedPreferences("wheat_app_data", Context.MODE_PRIVATE)
        val editor = prefs.edit()

        // 把 List 转换成字符串 (JSON)
        val jsonString = gson.toJson(diaryList)
        editor.putString("saved_diaries", jsonString)
        editor.apply()
    }

    // --- 📖 从手机读取数据 ---
    private fun loadFromStorage() {
        diaryList.clear()
        val prefs = requireContext().getSharedPreferences("wheat_app_data", Context.MODE_PRIVATE)
        val jsonString = prefs.getString("saved_diaries", null)

        if (jsonString != null) {
            // 如果有保存过的数据，就解析出来
            val type = object : TypeToken<List<Diary>>() {}.type
            val savedData: List<Diary> = gson.fromJson(jsonString, type)
            diaryList.addAll(savedData)
        } else {
            // 如果是第一次安装，没数据，就加载默认的模拟数据
            diaryList.addAll(MockData.DIARIES)
        }
    }
}
