package com.example.lab1ex2

import android.graphics.Color
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.google.ai.client.generativeai.GenerativeModel
import com.google.ai.client.generativeai.type.content
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        supportActionBar?.hide()

        val edtInput = findViewById<EditText>(R.id.edtInput)
        val btnSubmit = findViewById<Button>(R.id.btnSubmit)
        val txtEmoji = findViewById<TextView>(R.id.txtEmoji)
        val mainLayout = findViewById<LinearLayout>(R.id.mainLayout)

        // API KEY CỦA BẠN
        val myApiKey = "AIzaSyBAhnNhtUeUK9ISP9G79aMf-sn4kpk13_w"

        val generativeModel = GenerativeModel(
            modelName = "gemini-2.5-flash",
            apiKey = myApiKey,
            systemInstruction = content {
                text("Hãy phân tích cảm xúc của câu. Nếu vui/tích cực CHỈ trả về emoji 😃. Nếu buồn/tiêu cực CHỈ trả về emoji ☹️. Tuyệt đối không trả về chữ viết.")
            }
        )

        btnSubmit.setOnClickListener {
            val userText = edtInput.text.toString()
            if (userText.isNotBlank()) {
                txtEmoji.text = "⏳" // Hiển thị đồng hồ cát lúc đang chờ

                lifecycleScope.launch {
                    try {
                        val response = generativeModel.generateContent(userText)
                        val result = response.text?.trim() ?: ""

                        txtEmoji.text = result

                        // Đổi màu nền chính xác theo emoji
                        if (result.contains("😃")) {
                            mainLayout.setBackgroundColor(Color.parseColor("#00C853")) // Xanh lá
                        } else {
                            mainLayout.setBackgroundColor(Color.parseColor("#8B1A1A")) // Đỏ đô giống mẫu
                        }
                    } catch (e: Exception) {
                        txtEmoji.text = "⚠️"
                    }
                }
            }
        }
    }
}