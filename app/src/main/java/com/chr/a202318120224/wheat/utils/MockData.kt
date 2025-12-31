package com.chr.a202318120224.wheat.utils

import com.chr.a202318120224.wheat.model.Diary
import com.chr.a202318120224.wheat.model.Shop
import kotlin.random.Random

object MockData {
    // === 核心改动：增加这个变量作为“中转站” ===
    // 首页刷新后把数据存这儿，转盘页从这儿拿
    var currentShopList: List<Shop> = ArrayList()

    // 辅助数据生成器 (用于无网/无Key时的保底)
    private val PREFIXES = listOf("老北京", "正宗", "网红", "阿婆", "胖哥", "隔壁")
    private val FOODS = listOf("炸鸡", "火锅", "烧烤", "麻辣烫", "牛肉面", "汉堡")
    private val IMAGES = listOf("https://picsum.photos/500/500")

    fun getFakeMapData(): List<Shop> {
        val list = ArrayList<Shop>()
        for (i in 1..20) { // 生成多一点，方便后面随机取6个
            list.add(Shop(
                name = "${PREFIXES.random()}${FOODS.random()}",
                rating = 4.5,
                distance = "${Random.nextInt(100, 900)}m",
                tags = listOf(FOODS.random()),
                img = IMAGES.random()
            ))
        }
        return list
    }

    val DIARIES = listOf(Diary("2023-01-01", "好吃", "食堂"))
}
