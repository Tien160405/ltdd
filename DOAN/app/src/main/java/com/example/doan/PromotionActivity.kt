package com.example.doan

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.ImageView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.database.*

class PromotionActivity : AppCompatActivity() {
    private lateinit var recyclerView: RecyclerView
    private lateinit var promotionAdapter: PromotionAdapter
    private val promotionList = mutableListOf<Promotion>()
    private lateinit var database: DatabaseReference

    @SuppressLint("MissingInflatedId")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_promotion) // Đổi tên file XML nếu cần

        // Xử lý sự kiện khi nhấn nút quay lại
        val btnBack: ImageView = findViewById(R.id.btnBack)
        btnBack.setOnClickListener {
            finish()
        }

        // Khởi tạo RecyclerView
        recyclerView = findViewById(R.id.recyclerViewPromotions) // Cập nhật ID nếu cần
        recyclerView.layoutManager = LinearLayoutManager(this)


        promotionAdapter = PromotionAdapter(promotionList) { promotion ->
            Log.d("promotionActivity", "Selected promotion: Title: ${promotion.title}, Days: ${promotion.date}, Pot: ${promotion.location}")
            val intent = Intent(this, ShowInfoActivity::class.java)
            intent.putExtra("eventTitle", promotion.title)
            intent.putExtra("eventDays", promotion.date)
            intent.putExtra("eventImageUrl", promotion.imageUrl)
            intent.putExtra("eventPot", promotion.location)
            startActivity(intent)
        }
        recyclerView.adapter = promotionAdapter

        // Kết nối Firebase
        database = FirebaseDatabase.getInstance().reference.child("Promotion") // Đổi từ Event thành Promotion

        // Gọi hàm để lấy dữ liệu từ Firebase
        fetchPromotionsFromFirebase()
    }

    private fun fetchPromotionsFromFirebase() {
        database.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                promotionList.clear()

                for (promotionSnapshot in snapshot.children) {
                    val title = promotionSnapshot.child("title").getValue(String::class.java) ?: ""
                    val days = promotionSnapshot.child("days").getValue(String::class.java) ?: ""
                    val imageUrl = promotionSnapshot.child("image").getValue(String::class.java) ?: ""
                    val pot = promotionSnapshot.child("location").getValue(String::class.java) ?: ""
                    val promotion = Promotion(title, days, imageUrl, pot)
                    promotionList.add(promotion)
                }
                promotionList.reverse()
                promotionAdapter.updateList(promotionList)
            }

            override fun onCancelled(error: DatabaseError) {
                Toast.makeText(this@PromotionActivity, "Lỗi tải dữ liệu!", Toast.LENGTH_SHORT).show()
            }

        })

    }

}
