package com.example.doan

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity

class AdminActivity : AppCompatActivity() {

    @SuppressLint("MissingInflatedId")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_admin)

        // Ánh xạ các nút từ XML
        val btnManageEvents: Button = findViewById(R.id.btnManageEvents)
        val btnManagePromotions: Button = findViewById(R.id.btnManagePromotions)
        val btnManageTickets: Button = findViewById(R.id.btnManageTickets)
        val btnManageMovies: Button = findViewById(R.id.btnManageMovies)
        val btnManagepay: Button = findViewById(R.id.btnManagepay)
        val iEmail = intent.getStringExtra("userEmail")

        // Xử lý sự kiện click
        btnManageEvents.setOnClickListener {
            val intent = Intent(this, EventManagementActivity::class.java)
            startActivity(intent)
        }

        btnManagePromotions.setOnClickListener {
            val intent = Intent(this, PromotionManagementActivity::class.java)
            startActivity(intent)
        }

        btnManageTickets.setOnClickListener {
            val intent = Intent(this, SelectProvinceActivity::class.java)
            intent.putExtra("userEmail", iEmail)
            startActivity(intent)
        }

        btnManageMovies.setOnClickListener {
            val intent = Intent(this, FilmManagerActivity::class.java)
            startActivity(intent)
        }
        btnManagepay.setOnClickListener {
            val intent = Intent(this, ConfirmationActivity::class.java)
            startActivity(intent)
        }
    }
}
