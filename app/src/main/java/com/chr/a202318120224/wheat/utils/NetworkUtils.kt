package com.chr.a202318120224.wheat.utils

import android.content.Context
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.widget.Toast
import com.chr.a202318120224.wheat.model.AMapResponse
import com.chr.a202318120224.wheat.model.Shop
import com.google.gson.Gson
import okhttp3.*
import java.io.IOException

object NetworkUtils {

    private const val API_KEY = "bab9ab0f43a29410b5eb259eed948c19"
    private const val DEFAULT_LOCATION = "116.30576,39.95992"

    // === 新增：黑名单 (存最近展示过的店名) ===
    private val shownShopNames = HashSet<String>()
    // 限制：记录最近出现的多少个店？(5次刷新 x 6个店 = 30个)
    private const val MAX_HISTORY_SIZE = 30

    private val client = OkHttpClient()
    private val gson = Gson()

    fun fetchRealFood(context: Context, location: String? = null, callback: (List<Shop>) -> Unit) {

        val searchLocation = location ?: DEFAULT_LOCATION

        // === 距离调整为 2000 ===
        val url = "https://restapi.amap.com/v3/place/around?key=$API_KEY&location=$searchLocation&keywords=美食&radius=2000&extensions=all&offset=50"
        // offset=50 表示一次拿50条数据，这样才有足够的店供我们筛选

        Log.d("Wheat_Debug", "正在请求: $url")

        client.newCall(Request.Builder().url(url).build()).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                showToast(context, "网络错误: ${e.message}")
                returnMockData(callback)
            }

            override fun onResponse(call: Call, response: Response) {
                val json = response.body?.string()
                try {
                    if (json != null && json.contains("\"status\":\"1\"")) {
                        val amapData = gson.fromJson(json, AMapResponse::class.java)
                        val allShops = ArrayList<Shop>()

                        amapData.pois?.forEach { poi ->
                            val imgUrl = if (!poi.photos.isNullOrEmpty()) poi.photos[0].url ?: ""
                            else "https://picsum.photos/500/500?random=${poi.name.hashCode()}"

                            var rating = 4.0
                            try {
                                if (poi.biz_ext is Map<*, *>) {
                                    val r = poi.biz_ext["rating"]
                                    if (r is String) rating = r.toDoubleOrNull() ?: 4.0
                                }
                            } catch (e: Exception) { rating = 4.0 }

                            val distInt = poi.distance?.toIntOrNull() ?: 0
                            val distStr = if(distInt > 1000) String.format("%.1fkm", distInt/1000.0) else "${distInt}m"

                            allShops.add(Shop(poi.name, rating, distStr, listOf("美食"), imgUrl))
                        }

                        // === 核心：智能去重逻辑 ===
                        // 1. 从所有结果中，剔除掉已经在黑名单里的
                        val freshShops = allShops.filter { !shownShopNames.contains(it.name) }

                        // 2. 准备最终显示的列表
                        val finalShops: List<Shop>

                        if (freshShops.size >= 6) {
                            // 够用！直接从新鲜货里取6个
                            finalShops = freshShops.shuffled().take(6)
                        } else {
                            // 不够用了（说明周围店太少，或者刷太多次了）
                            // 策略：清空黑名单，重置循环，直接从全部店里取
                            shownShopNames.clear()
                            finalShops = allShops.shuffled().take(6)

                            // 弹个小提示 (可选)
                            // showToast(context, "周围店铺已全部看过一遍，开始重新循环")
                        }

                        // 3. 把这次选中的6个店加入黑名单
                        finalShops.forEach { shownShopNames.add(it.name) }

                        // 4. 如果黑名单太大了，就清空一下，防止内存泄漏 (虽说是字符串占不了多少内存)
                        if (shownShopNames.size > MAX_HISTORY_SIZE) {
                            shownShopNames.clear()
                        }

                        // 返回数据
                        if (finalShops.isEmpty()) {
                            showToast(context, "2km内没搜到店")
                            returnMockData(callback)
                        } else {
                            Handler(Looper.getMainLooper()).post { callback(finalShops) }
                        }

                    } else {
                        val info = if (json != null && json.contains("info")) {
                            json.substringAfter("\"info\":\"").substringBefore("\"")
                        } else "未知"
                        showToast(context, "API错误: $info")
                        returnMockData(callback)
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                    showToast(context, "数据异常: ${e.message}")
                    returnMockData(callback)
                }
            }
        })
    }

    private fun returnMockData(callback: (List<Shop>) -> Unit) {
        Handler(Looper.getMainLooper()).post {
            callback(MockData.getFakeMapData().shuffled().take(6))
        }
    }

    private fun showToast(context: Context, msg: String) {
        Handler(Looper.getMainLooper()).post {
            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
        }
    }
}
