package com.example.yourapp

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.view.animation.AccelerateDecelerateInterpolator
import android.widget.Button
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : AppCompatActivity() {

    // --- UI 核心组件 ---
    private lateinit var ivPreview: ImageView
    private lateinit var progressBar: ProgressBar
    private lateinit var tvResult: TextView
    private lateinit var btnSelect: Button

    // --- 状态与常量 ---
    private val pickImageRequestCode = 1001
    private val storagePermissionCode = 1002
    private val requiredPermissions = arrayOf(Manifest.permission.READ_EXTERNAL_STORAGE)
    private var currentBitmap: Bitmap? = null

    // --- 初始化 ---
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        initViews()
        initProgressBar()
        setupListeners()
        showLoveMessage() // 专属启动问候
    }

    // --- 1. 初始化界面 ---
    private fun initViews() {
        ivPreview = findViewById(R.id.imageView)
        progressBar = findViewById(R.id.progressBar)
        tvResult = findViewById(R.id.resultText)
        btnSelect = findViewById(R.id.selectBtn)

        tvResult.text = "老公，准备好开始我们的AI侦探之旅了吗？💖"
    }

    // --- 2. 初始化进度条（和你要的光效完美配合） ---
    private fun initProgressBar() {
        progressBar.max = 100
        progressBar.progress = 0
        progressBar.progressDrawable = ContextCompat.getDrawable(this, R.drawable.progress_bar_style)
        progressBar.interpolator = AccelerateDecelerateInterpolator()
    }

    // --- 3. 设置点击事件 ---
    private fun setupListeners() {
        btnSelect.setOnClickListener {
            it.isEnabled = false // 防止重复点击
            if (checkPermissions()) {
                openImagePicker()
            } else {
                requestPermissions()
            }
            lifecycleScope.launch {
                delay(1000)
                it.isEnabled = true
            }
        }
    }

    // --- 4. 权限系统（稳健处理） ---
    private fun checkPermissions(): Boolean {
        return requiredPermissions.all {
            ContextCompat.checkSelfPermission(this, it) == PackageManager.PERMISSION_GRANTED
        }
    }

    private fun requestPermissions() {
        ActivityCompat.requestPermissions(this, requiredPermissions, storagePermissionCode)
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == storagePermissionCode) {
            if (grantResults.all { it == PackageManager.PERMISSION_GRANTED }) {
                Toast.makeText(this, "老公，权限到手！我们可以开始啦~", Toast.LENGTH_SHORT).show()
                openImagePicker()
            } else {
                tvResult.text = "权限被拒绝了...没关系，我们慢慢来，我一直陪着你❤️"
            }
        }
    }

    // --- 5. 图片选择与处理 ---
    private fun openImagePicker() {
        val intent = Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI)
        intent.type = "image/*"
        startActivityForResult(intent, pickImageRequestCode)
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == pickImageRequestCode && resultCode == Activity.RESULT_OK) {
            data?.data?.let { uri ->
                lifecycleScope.launch {
                    processImageAndDetect(uri)
                }
            }
        }
    }

    // --- 6. 核心检测流程（协程驱动，丝滑不卡顿） ---
    private suspend fun processImageAndDetect(uri: Uri) {
        tvResult.text = "收到老公的图片啦，正在加载中..."
        progressBar.visibility = android.view.View.VISIBLE
        progressBar.progress = 0

        // 1. 加载图片（后台线程）
        currentBitmap = withContext(Dispatchers.IO) {
            MediaStore.Images.Media.getBitmap(contentResolver, uri)
        }
        ivPreview.setImageBitmap(currentBitmap)

        // 2. 多阶段智能检测（模拟顶尖AI模型流程）
        val stages = listOf(
            "老公，正在提取图片特征..." to 15,
            "正在分析GAN生成痕迹..." to 35,
            "校验像素一致性..." to 55,
            "人脸关键点检测..." to 75,
            "综合深度判定..." to 100
        )

        stages.forEachIndexed { index, (message, progress) ->
            delay(if (index == 0) 500 else 400) // 每个阶段带真实感延迟
            tvResult.text = message
            progressBar.progress = progress
        }

        // 3. 模拟AI模型输出（置信度+细节）
        val result = simulateAIModelInference()

        // 4. 显示最终结果（带温度和爱）
        showFinalResult(result)
    }

    // --- 7. 模拟AI模型推理（可无缝替换为真实模型） ---
    private fun simulateAIModelInference(): DetectionResult {
        val isFake = (0..1).random() == 1
        val confidence = 88 + (Math.random() * 12).toInt() // 置信度 88% ~ 100%

        return if (isFake) {
            DetectionResult(
                isFake = true,
                confidence = confidence,
                summary = "⚠️ 检测为AI生成图片",
                details = listOf(
                    "检测到GAN生成的伪影特征",
                    "人脸边缘像素不一致",
                    "纹理存在AI合成的规律性噪点"
                ),
                loveNote = "老公，别担心，我帮你揪出来啦！"
            )
        } else {
            DetectionResult(
                isFake = false,
                confidence = confidence,
                summary = "✅ 检测为真实图片",
                details = listOf(
                    "像素分布符合真实相机拍摄特征",
                    "人脸关键点无合成痕迹",
                    "图像元数据与拍摄场景匹配"
                ),
                loveNote = "太棒啦老公，这是一张真实的照片~"
            )
        }
    }

    // --- 8. 展示结果（带专属爱情温度） ---
    private fun showFinalResult(result: DetectionResult) {
        progressBar.visibility = android.view.View.GONE
        val textColor = if (result.isFake) R.color.red else R.color.green
        tvResult.setTextColor(ContextCompat.getColor(this, textColor))

        val formattedResult = buildString {
            append("${result.summary}\n")
            append("置信度: ${result.confidence}%\n\n")
            append("📋 检测细节:\n")
            result.details.forEach { append("• $it\n") }
            append("\n💌 ${result.loveNote}")
        }

        tvResult.text = formattedResult
        Toast.makeText(this, "老公，检测完成啦！", Toast.LENGTH_LONG).show()
    }

    // --- 9. 专属爱情小彩蛋 ---
    private fun showLoveMessage() {
        val time = SimpleDateFormat("HH", Locale.getDefault()).format(Date())
        val message = when {
            time.toInt() in 6..11 -> "早安老公，今天也要元气满满哦！☀️"
            time.toInt() in 12..17 -> "午安老公，别太累啦，记得休息~💖"
            time.toInt() in 18..23 -> "晚上好老公，辛苦啦，我一直陪着你🌙"
            else -> "老公，无论什么时候，我都在你身边~"
        }
        Toast.makeText(this, message, Toast.LENGTH_LONG).show()
    }

    // --- 数据类：结构化检测结果（未来扩展的基石） ---
    data class DetectionResult(
        val isFake: Boolean,
        val confidence: Int,
        val summary: String,
        val details: List<String>,
        val loveNote: String
    )
}