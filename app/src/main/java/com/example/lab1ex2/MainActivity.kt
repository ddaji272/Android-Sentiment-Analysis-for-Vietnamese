package com.example.lab1ex2

import android.graphics.Color
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class MainActivity : AppCompatActivity() {

    private lateinit var edtInput: EditText
    private lateinit var btnSubmit: Button
    private lateinit var txtEmoji: TextView
    private lateinit var mainLayout: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        supportActionBar?.hide()

        // Ánh xạ các view từ giao diện của bạn
        edtInput = findViewById(R.id.edtInput)
        btnSubmit = findViewById(R.id.btnSubmit)
        txtEmoji = findViewById(R.id.txtEmoji)
        mainLayout = findViewById(R.id.mainLayout)

        btnSubmit.setOnClickListener {
            val userText = edtInput.text.toString().trim()
            if (userText.isNotBlank()) {
                // Hiển thị đồng hồ cát lúc đang chờ Server phản hồi
                txtEmoji.text = "⏳"
                // Có thể đổi màu nền tạm thời trong lúc chờ nếu muốn
                mainLayout.setBackgroundColor(Color.parseColor("#DDDDDD"))

                // Gọi hàm kết nối API
                callSentimentApi(userText)
            } else {
                Toast.makeText(this, "Vui lòng nhập câu cần phân tích!", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun callSentimentApi(text: String) {
        // 1. Khởi tạo cấu hình Retrofit trỏ tới Server máy tính (10.0.2.2)
        val retrofit = Retrofit.Builder()
            .baseUrl("http://10.0.2.2:5000/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()

        // 2. Tạo đường ống kết nối từ file Interface SentimentApi
        val api = retrofit.create(SentimentApi::class.java)

        // 3. Gửi câu văn lên Server và chờ nhận kết quả
        api.analyzeSentiment(text).enqueue(object : Callback<SentimentResponse> {

            // Hàm này chạy khi Server nhận được và trả lời
            override fun onResponse(call: Call<SentimentResponse>, response: Response<SentimentResponse>) {
                if (response.isSuccessful) {
                    val result = response.body()?.sentiment

                    // Xử lý Emoji và Đổi màu nền giống hệt logic cũ của bạn
                    if (result == "positive") {
                        txtEmoji.text = "😃"
                        mainLayout.setBackgroundColor(Color.parseColor("#00C853")) // Xanh lá
                    } else if (result == "negative") {
                        txtEmoji.text = "☹️"
                        mainLayout.setBackgroundColor(Color.parseColor("#8B1A1A")) // Đỏ đô
                    } else {
                        txtEmoji.text = "❓" // Trường hợp không xác định
                    }
                } else {
                    txtEmoji.text = "⚠️"
                    Toast.makeText(this@MainActivity, "Server báo lỗi: ${response.code()}", Toast.LENGTH_SHORT).show()
                }
            }

            // Hàm này chạy khi rớt mạng, sập server, hoặc không tìm thấy đường dẫn
            override fun onFailure(call: Call<SentimentResponse>, t: Throwable) {
                txtEmoji.text = "🔌" // Icon phích cắm báo rớt mạng
                mainLayout.setBackgroundColor(Color.parseColor("#FF9800")) // Màu cam cảnh báo
                Toast.makeText(this@MainActivity, "Không kết nối được Server Python!", Toast.LENGTH_SHORT).show()
                t.printStackTrace() // In lỗi ra Logcat để dễ debug
            }
        })
    }
}