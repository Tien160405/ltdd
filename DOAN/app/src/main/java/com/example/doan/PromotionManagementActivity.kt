package com.example.doan

import android.annotation.SuppressLint
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

class PromotionManagementActivity : AppCompatActivity() {
    private lateinit var recyclerView: RecyclerView
    private lateinit var promotionAdapter: PromotionadminAdapter
    private val promotionList = mutableListOf<Promotion>()
    private lateinit var database: DatabaseReference

    @SuppressLint("MissingInflatedId")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.promotion_management_activity)

        recyclerView = findViewById(R.id.recyclerViewPromotions)
        recyclerView.layoutManager = LinearLayoutManager(this)
        // Khởi tạo Firebase Database
        database = FirebaseDatabase.getInstance().reference.child("Promotion")
        // Tạo dữ liệu mẫu
        loadPromotionData()

        // Khởi tạo Adapter
        promotionAdapter = PromotionadminAdapter(promotionList, ::editPromotion, ::deletePromotion)
        recyclerView.adapter = promotionAdapter

        findViewById<Button>(R.id.btnUpdatePromotion).setOnClickListener {
            addPromotion()
        }
    }

    private fun addPromotion() {
        val title = findViewById<EditText>(R.id.edtPromotionTitle).text.toString()
        val date = findViewById<EditText>(R.id.edtPromotionDate).text.toString()
        val location = findViewById<EditText>(R.id.edtPromotionLocation).text.toString()
        val imageUrl = findViewById<EditText>(R.id.edtPromotionImage).text.toString()

        if (title.isNotEmpty() && date.isNotEmpty() && location.isNotEmpty()) {
            savePromotionToDatabase(title, date, location, imageUrl)
            Toast.makeText(this, "Đã thêm khuyến mãi!", Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(this, "Vui lòng nhập đầy đủ thông tin!", Toast.LENGTH_SHORT).show()
        }
    }

    private fun editPromotion(promotion: Promotion) {
        Toast.makeText(this, "Chỉnh sửa: ${promotion.title}", Toast.LENGTH_SHORT).show()
        // TODO: Mở dialog hoặc màn hình chỉnh sửa chi tiết
    }

    private fun deletePromotion(promotion: Promotion) {
        val promotionRef = database.orderByChild("title").equalTo(promotion.title)

        promotionRef.addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                for (promotionSnapshot in snapshot.children) {
                    promotionSnapshot.ref.removeValue()
                }
                // Xóa khỏi danh sách hiển thị
                promotionList.remove(promotion)
                promotionAdapter.updateList(promotionList)

                Toast.makeText(this@PromotionManagementActivity, "Đã xóa khuyến mãi!", Toast.LENGTH_SHORT).show()
            }
            override fun onCancelled(error: DatabaseError) {
                Toast.makeText(this@PromotionManagementActivity, "Lỗi khi xóa!", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun savePromotionToDatabase(title: String, days: String, location: String, image: String) {
        val promotionId = database.push().key // Tạo ID ngẫu nhiên
        val promotion = PromotionAdmin(title, days, location, image)

        if (promotionId != null) {
            database.child(promotionId).setValue(promotion)
                .addOnSuccessListener {
                    Toast.makeText(this, "Đăng ký thành công!", Toast.LENGTH_SHORT).show()
                    findViewById<EditText>(R.id.edtPromotionTitle).setText("")
                    findViewById<EditText>(R.id.edtPromotionDate).setText("")
                    findViewById<EditText>(R.id.edtPromotionLocation).setText("")
                    findViewById<EditText>(R.id.edtPromotionImage).setText("")
                }
                .addOnFailureListener {
                    Toast.makeText(this, "Đăng ký thất bại!", Toast.LENGTH_SHORT).show()
                }
        }
    }

    private fun loadPromotionData() {
        database.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                promotionList.clear()

                for (userSnapshot in snapshot.children) {
                    val title = userSnapshot.child("title").getValue(String::class.java) ?: ""
                    val days = userSnapshot.child("days").getValue(String::class.java) ?: ""
                    val location = userSnapshot.child("location").getValue(String::class.java) ?: ""

                    val promotion = Promotion(title, days,"", location)
                    promotionList.add(promotion)
                }
                promotionList.reverse()
                promotionAdapter.updateList(promotionList) // Cập nhật RecyclerView
            }

            override fun onCancelled(error: DatabaseError) {
                Toast.makeText(this@PromotionManagementActivity, "Lỗi tải dữ liệu!", Toast.LENGTH_SHORT).show()
            }
        })
    }
}

data class PromotionAdmin(
    val title: String = "",
    val days: String = "",
    val location: String = "",
    val image: String = ""
)
