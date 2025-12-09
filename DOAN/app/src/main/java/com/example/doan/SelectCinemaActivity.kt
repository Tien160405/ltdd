package com.example.doan

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.ImageView
import android.widget.ListView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class SelectCinemaActivity : AppCompatActivity() {

    @SuppressLint("MissingInflatedId")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_select_cinema)
        // Xử lý sự kiện khi nhấn nút quay lại
        val btnBack: ImageView = findViewById(R.id.btnBack)
        btnBack.setOnClickListener {
            finish()
        }
        val tvProvince: TextView = findViewById(R.id.tvProvince)
        val listView: ListView = findViewById(R.id.listViewCinemas)
        val title = intent.getStringExtra("FILM_TITLE")
        val details = intent.getStringExtra("FILM_DETAILS")
        val posterUrl = intent.getStringExtra("FILM_POSTER_URL")
        val iEmail = intent.getStringExtra("userEmail")
        val province = intent.getStringExtra("province") ?: "Không xác định"
        tvProvince.text = "Tỉnh: $province"

        val cinemas = when (province) {
            "Hà Nội" -> listOf("CGV Vincom", "Lotte Landmark", "BHD Star")
            "TP. Hồ Chí Minh" -> listOf("CGV Sư Vạn Hạnh", "Mega GS", "BHD Phạm Ngọc Thạch")
            "Đà Nẵng" -> listOf("CGV Đà Nẵng", "Lotte Đà Nẵng")
            else -> listOf("Chưa có rạp tại khu vực này")
        }
        listView.setOnItemClickListener { _, _, position, _ ->
            val selectedCinema = cinemas[position]
            if (title == null || details == null || posterUrl == null) {
                val intent = Intent(this, FilmActivity::class.java)
                intent.putExtra("cinema", selectedCinema)
                intent.putExtra("province", province)
                intent.putExtra("userEmail", iEmail)

                startActivity(intent)
            }
            else{
                val intent = Intent(this, BookingActivity::class.java)
                intent.putExtra("cinema", selectedCinema)
                intent.putExtra("province", province)
                intent.putExtra("userEmail", iEmail)
                intent.putExtra("FILM_TITLE", title as String)
                intent.putExtra("FILM_DETAILS", details as String)
                intent.putExtra("FILM_POSTER_URL", posterUrl as String)
                startActivity(intent)
            }


        }

        val adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, cinemas)
        listView.adapter = adapter
    }
}