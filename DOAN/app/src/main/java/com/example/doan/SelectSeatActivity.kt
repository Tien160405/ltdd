package com.example.doan

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Button
import android.widget.GridView
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

class SelectSeatActivity : AppCompatActivity() {
    private lateinit var seatAdapter: SeatAdapter
    private lateinit var btnConfirm: Button
    private lateinit var database: DatabaseReference

    @SuppressLint("MissingInflatedId")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_select_seat)
        val btnBack: ImageView = findViewById(R.id.btnBack)
        btnBack.setOnClickListener {
            finish()
        }
        val tvCinema: TextView = findViewById(R.id.tvCinema)
        val gridView: GridView = findViewById(R.id.gridViewSeats)
        btnConfirm = findViewById(R.id.btnConfirm)
//        database = FirebaseDatabase.getInstance().reference.child("Films")
//        database.addValueEventListener(object : ValueEventListener {
//            override fun onDataChange(snapshot: DataSnapshot) {
//
//
//                for (eventSnapshot in snapshot.children) {
//                    val name = eventSnapshot.child("name").getValue(String::class.java) ?: ""
//                    val days = eventSnapshot.child("releaseDate").getValue(String::class.java) ?: ""
//                    val imageUrl = eventSnapshot.child("url").getValue(String::class.java) ?: ""
//                    val time = eventSnapshot.child("duration").getValue(String::class.java) ?: ""
//                    val type = eventSnapshot.child("genre").getValue(String::class.java) ?: ""
//                    val directors = eventSnapshot.child("directora").getValue(String::class.java) ?: ""
//                    val filmsss = Film(name,"Thời lượng: "+ time,"Khởi chiếu: "+ days,"Thể loại: "+type,"Đạo diễn: "+directors,imageUrl)
//
//                }
//            }
//            override fun onCancelled(error: DatabaseError) {
//                Toast.makeText(this@SelectSeatActivity, "Lỗi tải dữ liệu!", Toast.LENGTH_SHORT).show()
//            }
//        })

        val cinema = intent.getStringExtra("cinema") ?: "Không xác định"
        val title = intent.getStringExtra("FILM_TITLE")
        val details = intent.getStringExtra("FILM_DETAILS")
        val posterUrl = intent.getStringExtra("FILM_POSTER_URL")
        val lich = intent.getStringExtra("LICH")
        val iEmail = intent.getStringExtra("userEmail")
        val province = intent.getStringExtra("province") ?: "Không xác định"
        Log.d("ButtonInfo", "Text of the button: $lich")
        var s1:String =""
        var s2:String =""
        var s3:String =""
        tvCinema.text = "Rạp: $cinema"
        val gheList = mutableListOf<String>()
        database = FirebaseDatabase.getInstance().getReference("Ticker")
        database.addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                if (snapshot.exists()) {
                    for (userSnapshot in snapshot.children) {
                        val lichs = userSnapshot.child("lich").getValue(String::class.java)
                        val phim = userSnapshot.child("phim").getValue(String::class.java)
                        val rap = userSnapshot.child("rap").getValue(String::class.java)

                        // Kiểm tra các điều kiện
                        if (lichs == lich && phim == title && cinema == rap) {
                            val ghe = userSnapshot.child("ghe").getValue(String::class.java)
                            if (ghe != null) {
                                val gheArray = ghe.split(",").map { it.trim() }
                                gheList.addAll(gheArray)
                            }
                        }
                    }
                    seatAdapter.disableSeats(gheList)
                    for (ghe in gheList) {
                        Log.d("Ghe", ghe) // Hoặc xử lý mảng gheArray
                    }
                } else {
                    Toast.makeText(applicationContext, "Không tìm thấy thông tin!", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onCancelled(error: DatabaseError) {
                Toast.makeText(applicationContext, "Lỗi khi lấy dữ liệu!", Toast.LENGTH_SHORT).show()
            }
        })


        // Danh sách ghế từ A1 đến F5
        val seats = mutableListOf<String>()
        for (row in 'A'..'F') {
            for (col in 1..5) {
                seats.add("$row$col")
            }
        }

        seatAdapter = SeatAdapter(this, seats)
        gridView.adapter = seatAdapter

        // Ẩn nút xác nhận lúc đầu
        btnConfirm.visibility = View.GONE

        // Sự kiện chọn ghế
        gridView.setOnItemClickListener { _, _, position, _ ->
            val selectedSeat = seats[position]
            seatAdapter.toggleSeatSelection(selectedSeat) // Đổi màu ghế
            val selectedSeatsCount = seatAdapter.getSelectedSeats().size
            s1 = selectedSeatsCount.toString()
            val selectedSeats = seatAdapter.getSelectedSeats()
            s2 = seatAdapter.getSelectedSeats().joinToString(", ")
            val selectedPositions = selectedSeats.map { seat ->
                seats.indexOf(seat)
            }
            s3 = selectedPositions.toString()
//            Log.d("SelectedSeats", "Vị trí ghế đã chọn: $selectedPositions")
//            Log.d("SelectedSeats", "Ghế đã chọn: ${selectedSeats.joinToString(", ")}")
//            Log.d("ButtonInfo", "Text of the button: $selectedSeatsCount")
            Log.d("SelectedSeats", "số lượng: $s1")
            Log.d("SelectedSeats", "Ghế đã chọn: $s2")
            Log.d("ButtonInfo", "Vị trí ghế đã chọn: $s3")

            // Kiểm tra danh sách ghế được chọn để hiện/ẩn nút xác nhận
            if (seatAdapter.getSelectedSeats().isNotEmpty()) {
                btnConfirm.visibility = View.VISIBLE
            } else {
                btnConfirm.visibility = View.GONE
            }
        }

        // Xác nhận đặt vé
//        btnConfirm.setOnClickListener {
//            val selectedSeats = seatAdapter.getSelectedSeats().joinToString(", ")
//            Toast.makeText(this, "Ghế đã đặt: $selectedSeats", Toast.LENGTH_SHORT).show()
//        }
        // Xác nhận đặt vé -> Chuyển sang trang xác nhận
        btnConfirm.setOnClickListener {
            val selectedSeats = seatAdapter.getSelectedSeats()
            if (selectedSeats.isEmpty()) {
                Toast.makeText(this, "Vui lòng chọn ít nhất một ghế!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val totalPrice = selectedSeats.size * 50000 // Giá mỗi ghế là 50.000 VND

            // Chuyển sang trang xác nhận
            val intent = Intent(this, ConfirmActivity::class.java).apply {
                putExtra("selectedSeats", selectedSeats.joinToString(", "))
                putExtra("totalPrice", totalPrice)
                putExtra("cinema", cinema)
                putExtra("Ghe", s2)
                putExtra("province", province)
                putExtra("FILM_TITLE", title as String)
                putExtra("FILM_DETAILS", details as String)
                putExtra("LICH", lich)
                putExtra("userEmail", iEmail)
                putExtra("FILM_POSTER_URL", posterUrl as String)
            }
            startActivity(intent)
        }
    }
}
