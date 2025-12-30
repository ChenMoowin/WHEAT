package com.chr.a202318120224.wheat

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment // 重点检查这里：必须是 androidx
import com.chr.a202318120224.wheat.ui.decision.DecisionFragment
import com.chr.a202318120224.wheat.ui.diary.DiaryFragment
import com.chr.a202318120224.wheat.ui.home.HomeFragment
import com.google.android.material.bottomnavigation.BottomNavigationView

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // 实例化 Fragment
        val homeFragment = HomeFragment()
        val decisionFragment = DecisionFragment()
        val diaryFragment = DiaryFragment()

        // 默认显示首页
        setCurrentFragment(homeFragment)

        // 设置点击监听
        findViewById<BottomNavigationView>(R.id.bottom_nav).setOnItemSelectedListener {
            when (it.itemId) {
                R.id.nav_home -> setCurrentFragment(homeFragment)
                R.id.nav_decision -> setCurrentFragment(decisionFragment)
                R.id.nav_diary -> setCurrentFragment(diaryFragment)
            }
            true
        }
    }

    private fun setCurrentFragment(fragment: Fragment) {
        // 这里必须使用 supportFragmentManager
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, fragment)
            .commit()
    }
}
