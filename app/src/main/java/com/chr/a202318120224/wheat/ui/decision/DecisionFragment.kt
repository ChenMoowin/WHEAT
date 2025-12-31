package com.chr.a202318120224.wheat.ui.decision

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import androidx.fragment.app.Fragment
import com.chr.a202318120224.wheat.R
import com.chr.a202318120224.wheat.utils.MockData

class DecisionFragment : Fragment(R.layout.fragment_decision) {

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val spinWheel = view.findViewById<SpinWheelView>(R.id.spin_wheel)
        val btnStart = view.findViewById<Button>(R.id.btn_start_decision)
        val tvResult = view.findViewById<TextView>(R.id.tv_decision_result)

        // === 核心改动：读取首页的数据 ===
        // 如果仓库里有数据，就提取店名给转盘；如果没数据(比如刚打开App没走首页)，就用默认备选
        val currentShops = MockData.currentShopList
        if (currentShops.isNotEmpty()) {
            val names = currentShops.map { it.name } // 提取店名
            spinWheel.setOptions(names) // 更新转盘
            tvResult.text = "备选：${names.size} 家店 (来自推荐页)"
        } else {
            tvResult.text = "暂无推荐数据，请先去首页刷新"
        }

        btnStart.setOnClickListener {
            btnStart.isEnabled = false
            tvResult.text = "命运齿轮转动中..."

            spinWheel.startSpin { result ->
                activity?.runOnUiThread {
                    tvResult.text = "今晚就吃：$result"
                    btnStart.isEnabled = true
                }
            }
        }
    }

    // 每次回到这个页面，都刷新一下数据(防止在首页刷新后，这里没变)
    override fun onResume() {
        super.onResume()
        view?.let { onViewCreated(it, null) }
    }
}
