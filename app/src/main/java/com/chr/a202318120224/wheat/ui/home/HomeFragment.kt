package com.chr.a202318120224.wheat.ui.home

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.location.LocationManager
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.app.ActivityCompat
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.chr.a202318120224.wheat.R
import com.chr.a202318120224.wheat.ui.map.MapActivity
import com.chr.a202318120224.wheat.utils.MockData
import com.chr.a202318120224.wheat.utils.NetworkUtils
import com.google.android.material.floatingactionbutton.FloatingActionButton

class HomeFragment : Fragment(R.layout.fragment_home) {

    private var tvTitle: TextView? = null
    private var recyclerView: RecyclerView? = null

    // 权限回调
    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean ->
        if (isGranted) {
            getLocationAndLoadData(isForceRefresh = true) // 权限申请成功，强制加载一次
        } else {
            Toast.makeText(context, "定位权限被拒绝", Toast.LENGTH_SHORT).show()
            loadDataWithLocation(null)
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        tvTitle = view.findViewById(R.id.tv_title)
        recyclerView = view.findViewById(R.id.recycler_view_shops)
        val btnRefresh = view.findViewById<View>(R.id.btn_refresh)
        recyclerView?.layoutManager = LinearLayoutManager(context)

        // === 核心修复逻辑 ===
        // 只有当全局仓库 (MockData.currentShopList) 是空的时候，才自动加载。
        // 如果已经有数据了（说明是从别的页面切回来的），就直接显示旧数据，不再请求！
        if (MockData.currentShopList.isEmpty()) {
            checkPermissionAndLoad()
        } else {
            // 直接显示缓存的数据
            Log.d("Wheat_Debug", "使用缓存数据，不刷新")
            tvTitle?.text = "为您推荐 ${MockData.currentShopList.size} 家好店"
            recyclerView?.adapter = ShopAdapter(MockData.currentShopList)
        }

        // 按钮点击：强制刷新
        btnRefresh?.setOnClickListener {
            btnRefresh.animate().rotationBy(360f).setDuration(500).start()
            // 只有点按钮时，才去重新检查权限并请求网络
            checkPermissionAndLoad(isForceRefresh = true)
        }

        view.findViewById<FloatingActionButton>(R.id.fab_map)?.setOnClickListener {
            startActivity(Intent(context, MapActivity::class.java))
        }
    }

    // 增加了一个参数 isForceRefresh
    private fun checkPermissionAndLoad(isForceRefresh: Boolean = false) {
        if (ActivityCompat.checkSelfPermission(
                requireContext(),
                Manifest.permission.ACCESS_FINE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            requestPermissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
        } else {
            // 如果是强制刷新(点按钮)，或者没数据，才去定位加载
            if (isForceRefresh || MockData.currentShopList.isEmpty()) {
                getLocationAndLoadData(isForceRefresh)
            }
        }
    }

    private fun getLocationAndLoadData(isForceRefresh: Boolean) {
        tvTitle?.text = "正在定位..."
        val locationManager = requireContext().getSystemService(Context.LOCATION_SERVICE) as LocationManager

        try {
            val location = locationManager.getLastKnownLocation(LocationManager.NETWORK_PROVIDER)
                ?: locationManager.getLastKnownLocation(LocationManager.GPS_PROVIDER)

            if (location != null) {
                val locationString = "${location.longitude},${location.latitude}"
                loadDataWithLocation(locationString)
            } else {
                tvTitle?.text = "定位失败，搜索默认区域..."
                loadDataWithLocation(null)
            }
        } catch (e: SecurityException) {
            loadDataWithLocation(null)
        }
    }

    private fun loadDataWithLocation(location: String?) {
        tvTitle?.text = "正在搜索周边..."
        NetworkUtils.fetchRealFood(requireContext(), location) { shops ->
            // 更新仓库
            MockData.currentShopList = shops

            if (shops.isEmpty()) {
                tvTitle?.text = "暂无数据"
            } else {
                tvTitle?.text = "为您推荐 ${shops.size} 家好店"
                recyclerView?.adapter = ShopAdapter(shops)
            }
        }
    }
}
