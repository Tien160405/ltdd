package com.example.doan

import android.content.Intent
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.ImageView
import android.widget.ListView
import androidx.appcompat.app.AppCompatActivity

class SelectProvinceActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_select_province)
        val title = intent.getStringExtra("FILM_TITLE")
        val details = intent.getStringExtra("FILM_DETAILS")
        val posterUrl = intent.getStringExtra("FILM_POSTER_URL")
        val iEmail = intent.getStringExtra("userEmail")
        val listView: ListView = findViewById(R.id.listViewProvinces)
        val provinces = listOf("Hà Nội", "TP. Hồ Chí Minh", "Đà Nẵng", "Hải Phòng", "Cần Thơ")

        val adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, provinces)
        listView.adapter = adapter
        // Xử lý sự kiện khi nhấn nút quay lại
        val btnBack: ImageView = findViewById(R.id.btnBack)
        btnBack.setOnClickListener {
            finish()
        }
        listView.setOnItemClickListener { _, _, position, _ ->
            val selectedProvince = provinces[position]
            val intent = Intent(this, SelectCinemaActivity::class.java)
            intent.putExtra("province", selectedProvince)
            intent.putExtra("userEmail", iEmail)
            intent.putExtra("FILM_TITLE", title)
            intent.putExtra("FILM_DETAILS", details)
            intent.putExtra("FILM_POSTER_URL", posterUrl)
            startActivity(intent)
        }
    }
}
