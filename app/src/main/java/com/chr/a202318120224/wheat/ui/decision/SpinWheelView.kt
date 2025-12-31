package com.chr.a202318120224.wheat.ui.decision

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.util.AttributeSet
import android.view.View
import android.view.animation.DecelerateInterpolator
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

class SpinWheelView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : View(context, attrs) {

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private var options = listOf("火锅", "烧烤", "米线", "汉堡", "日料", "食堂")
    private val colors = listOf(
        Color.parseColor("#FFD700"), Color.parseColor("#FFA500"),
        Color.parseColor("#FF4500"), Color.parseColor("#87CEEB"),
        Color.parseColor("#98FB98"), Color.parseColor("#DDA0DD")
    )
    private var startAngle = 0f
    private var radius = 0f
    private var centerX = 0f
    private var centerY = 0f

    init {
        textPaint.color = Color.BLACK
        textPaint.textSize = 40f
        textPaint.textAlign = Paint.Align.CENTER
    }

    fun setOptions(newOptions: List<String>) {
        options = newOptions
        invalidate()
    }

    fun startSpin(onFinish: (String) -> Unit) {
        val randomRounds = (5..10).random()
        val randomAngle = (0..360).random().toFloat()
        val totalRotation = randomRounds * 360 + randomAngle

        val animator = ValueAnimator.ofFloat(startAngle, startAngle + totalRotation)
        animator.duration = 3000
        animator.interpolator = DecelerateInterpolator()
        animator.addUpdateListener {
            startAngle = it.animatedValue as Float
            startAngle %= 360
            invalidate()
        }
        animator.start()

        // 计算结果
        postDelayed({
            // 简单的结果计算逻辑
            val itemAngle = 360 / options.size
            // 指针通常在右侧(0度)或上方(270度)，这里假设指针在右侧(0度)
            // 实际计算需要根据startAngle的反方向
            val normalizedAngle = (360 - (startAngle % 360)) % 360
            val index = (normalizedAngle / itemAngle).toInt() % options.size
            onFinish(options[index])
        }, 3000)
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        centerX = w / 2f
        centerY = h / 2f
        radius = min(w, h) / 2f * 0.8f
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        if (options.isEmpty()) return

        val sweepAngle = 360f / options.size
        val rect = RectF(centerX - radius, centerY - radius, centerX + radius, centerY + radius)

        for (i in options.indices) {
            paint.color = colors[i % colors.size]
            canvas.drawArc(rect, startAngle + i * sweepAngle, sweepAngle, true, paint)

            // 绘制文字
            val angle = Math.toRadians((startAngle + i * sweepAngle + sweepAngle / 2).toDouble())
            val textX = centerX + (radius * 0.6f) * cos(angle).toFloat()
            val textY = centerY + (radius * 0.6f) * sin(angle).toFloat() + 15f // 简单垂直居中
            canvas.drawText(options[i], textX, textY, textPaint)
        }

        // 绘制中心圆点
        paint.color = Color.WHITE
        canvas.drawCircle(centerX, centerY, radius * 0.1f, paint)
    }
}
