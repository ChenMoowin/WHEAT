package com.chr.a202318120224.wheat.ui.map

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.chr.a202318120224.wheat.R

class MapActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_map) // 布局里放一个MapView占位图和一个按钮

        findViewById<Button>(R.id.btn_open_real_map).setOnClickListener {
            // 尝试打开高德或百度地图搜索“美食”
            val uri = Uri.parse("geo:0,0?q=美食")
            val mapIntent = Intent(Intent.ACTION_VIEW, uri)
            if (mapIntent.resolveActivity(packageManager) != null) {
                startActivity(mapIntent)
            } else {
                Toast.makeText(this, "未检测到地图应用", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
