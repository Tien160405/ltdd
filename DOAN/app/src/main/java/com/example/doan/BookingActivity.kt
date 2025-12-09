package com.example.doan

import android.annotation.SuppressLint
import android.content.Intent
import android.graphics.Color
import android.icu.util.Calendar
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.bumptech.glide.Glide
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.GenericTypeIndicator
import com.google.firebase.database.ValueEventListener

class BookingActivity : AppCompatActivity() {
    private lateinit var filmTitle: TextView
    private lateinit var filmDetails: TextView
    private lateinit var moviePoster: ImageView
    private lateinit var buyTicketButton: Button
    private lateinit var lich1: Button
    private lateinit var lich2: Button
    private lateinit var lich3: Button
    private lateinit var lich4: Button
    private lateinit var lich5: Button
    private lateinit var buttons: List<Button>
    private lateinit var database: DatabaseReference

    @SuppressLint("MissingInflatedId")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_booking)
        val btnBack: ImageView = findViewById(R.id.btnBack)
        btnBack.setOnClickListener {
            finish()
        }
        filmTitle = findViewById(R.id.filmTitle)
        filmDetails = findViewById(R.id.filmDetails)
        moviePoster = findViewById(R.id.moviePoster)
        buyTicketButton = findViewById(R.id.buyTicketButton)
        lich1 = findViewById(R.id.lich1)
        lich2 = findViewById(R.id.lich2)
        lich3 = findViewById(R.id.lich3)
        lich4 = findViewById(R.id.lich4)
        lich5 = findViewById(R.id.lich5)
        lich1.visibility = View.GONE
        lich2.visibility = View.GONE
        lich3.visibility = View.GONE
        lich4.visibility = View.GONE
        lich5.visibility = View.GONE
        buyTicketButton.visibility = View.GONE
        // Khởi tạo danh sách nút
        buttons = listOf(
            findViewById(R.id.buttonCN),
            findViewById(R.id.buttonT2),
            findViewById(R.id.buttonT3),
            findViewById(R.id.buttonT4),
            findViewById(R.id.buttonT5),
            findViewById(R.id.buttonT6),
            findViewById(R.id.buttonT7)
        )

        // Nhận dữ liệu từ Intent
        val cinema = intent.getStringExtra("cinema") ?: "Không xác định"
        val title = intent.getStringExtra("FILM_TITLE")
        val details = intent.getStringExtra("FILM_DETAILS")
        val posterUrl = intent.getStringExtra("FILM_POSTER_URL")
        val province = intent.getStringExtra("province") ?: "Không xác định"
        val iEmail = intent.getStringExtra("userEmail")
        val CN = mutableListOf<Int>()
        val T2 = mutableListOf<Int>()
        val T3 = mutableListOf<Int>()
        val T4 = mutableListOf<Int>()
        val T5 = mutableListOf<Int>()
        val T6 = mutableListOf<Int>()
        val T7 = mutableListOf<Int>()


        // Hiển thị thông tin phim
        filmTitle.text = title
        //filmDetails.text = details

        // Tải ảnh
        if (posterUrl != null) {
            Glide.with(this)
                .load(posterUrl)
                .into(moviePoster)
        }

        database = FirebaseDatabase.getInstance().reference.child("Films")
        database.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                for (eventSnapshot in snapshot.children) {
                    val name = eventSnapshot.child("name").getValue(String::class.java) ?: ""
                    val days = eventSnapshot.child("releaseDate").getValue(String::class.java) ?: ""
                    val imageUrl = eventSnapshot.child("url").getValue(String::class.java) ?: ""
                    val time = eventSnapshot.child("duration").getValue(String::class.java) ?: ""
                    val type = eventSnapshot.child("genre").getValue(String::class.java) ?: ""
                    val directors = eventSnapshot.child("director").getValue(String::class.java) ?: ""
                    val cinemasSnapshot = eventSnapshot.child("cinemas")
                    if (name == title) {
                        Log.d("CinemaInfo", cinema)
                        for (cinemaSnapshot in cinemasSnapshot.children) {
                            val location = cinemaSnapshot.child("location").getValue(String::class.java) ?: ""
                            val theater = cinemaSnapshot.child("theater").getValue(String::class.java) ?: ""
                            val schedule = cinemaSnapshot.child("schedule")
                            if(theater == cinema){
                                filmDetails.text = details
                            // In thông tin phim và địa điểm
                            Log.d("CinemaInfo", "Film: $name, Release Date: $days, Image URL: $imageUrl, Duration: $time, Genre: $type, Director: $directors")
                            Log.d("CinemaInfo", "Location: $location, Theater: $theater")


                                val N1 = cinemaSnapshot.child("schedule").child("Chủ Nhật")
                                for (child in N1.children) {
                                    val value = child.getValue(Int::class.java) // Lấy giá trị dưới dạng Int
                                    value?.let { CN.add(it) } // Thêm vào danh sách nếu không null
                                }

                                val N2 = cinemaSnapshot.child("schedule").child("Thứ Hai")
                                for (child in N2.children) {
                                    val value = child.getValue(Int::class.java) // Lấy giá trị dưới dạng Int
                                    value?.let { T2.add(it) } // Thêm vào danh sách nếu không null
                                }

                                val N3 = cinemaSnapshot.child("schedule").child("Thứ Ba")
                                for (child in N3.children) {
                                    val value = child.getValue(Int::class.java) // Lấy giá trị dưới dạng Int
                                    value?.let { T3.add(it) } // Thêm vào danh sách nếu không null
                                }

                                val N4 = cinemaSnapshot.child("schedule").child("Thứ Tư")
                                for (child in N4.children) {
                                    val value = child.getValue(Int::class.java) // Lấy giá trị dưới dạng Int
                                    value?.let { T4.add(it) } // Thêm vào danh sách nếu không null
                                }

                                val N5 = cinemaSnapshot.child("schedule").child("Thứ Năm")
                                for (child in N5.children) {
                                    val value = child.getValue(Int::class.java) // Lấy giá trị dưới dạng Int
                                    value?.let { T5.add(it) } // Thêm vào danh sách nếu không null
                                }

                                val N6 = cinemaSnapshot.child("schedule").child("Thứ Sáu")
                                for (child in N6.children) {
                                    val value = child.getValue(Int::class.java) // Lấy giá trị dưới dạng Int
                                    value?.let { T6.add(it) } // Thêm vào danh sách nếu không null
                                }

                                val N7 = cinemaSnapshot.child("schedule").child("Thứ Bảy")
                                for (child in N7.children) {
                                    val value = child.getValue(Int::class.java) // Lấy giá trị dưới dạng Int
                                    value?.let { T7.add(it) } // Thêm vào danh sách nếu không null
                                }


                                break
                            }else
                                filmDetails.text = "Chưa có lịch chiếu"

                        }
                        break
                    }

                    }
            }
            override fun onCancelled(error: DatabaseError) {
                Toast.makeText(this@BookingActivity, "Lỗi tải dữ liệu!", Toast.LENGTH_SHORT).show()
            }
        })





        // Thiết lập sự kiện click cho từng nút
        buttons.forEach { button ->
            button.setOnClickListener {
                // Đặt lại màu cho tất cả nút
                buttons.forEach { btn ->
                    btn.setBackgroundColor(ContextCompat.getColor(this, R.color.white))
                    btn.setTextColor(ContextCompat.getColor(this, R.color.black))
                }
                // Đổi màu cho nút được nhấn
                button.setBackgroundColor(ContextCompat.getColor(this, R.color.red)) // Màu khi được chọn
                button.setTextColor(ContextCompat.getColor(this, R.color.white)) // Màu chữ khi được chọn
            }
        }
        // Lấy ngày hiện tại và thay đổi màu sắc cho các nút
        val calendar = Calendar.getInstance()
        val dayOfWeek = calendar.get(Calendar.DAY_OF_WEEK)

        // Đổi màu cho nút tương ứng với ngày hiện tại
        val selectedButtonIndex = when (dayOfWeek) {
            Calendar.SUNDAY -> 0  // CN
            Calendar.MONDAY -> 1   // T2
            Calendar.TUESDAY -> 2  // T3
            Calendar.WEDNESDAY -> 3 // T4
            Calendar.THURSDAY -> 4  // T5
            Calendar.FRIDAY -> 5    // T6
            Calendar.SATURDAY -> 6  // T7
            else -> -1  // Không có ngày hợp lệ
        }
        // Nếu có ngày hợp lệ, đổi màu cho nút tương ứng thành màu xám
        if (selectedButtonIndex != -1) {
            buttons[selectedButtonIndex].setBackgroundColor(Color.GRAY) // Màu xám khi được chọn
            buttons[selectedButtonIndex].setTextColor(Color.WHITE) // Màu chữ trắng khi được chọn
        }
        // Đổi màu cho nút tương ứng với ngày hiện tại

        when (dayOfWeek) {
            Calendar.SUNDAY -> {
                buttons[0].setBackgroundColor(Color.GRAY) // CN
            }
            Calendar.MONDAY -> {
                buttons[1].setBackgroundColor(Color.GRAY) // T2
            }
            Calendar.TUESDAY -> {
                buttons[2].setBackgroundColor(Color.GRAY) // T3
            }
            Calendar.WEDNESDAY -> {
                buttons[3].setBackgroundColor(Color.GRAY) // T4
            }
            Calendar.THURSDAY -> {
                buttons[4].setBackgroundColor(Color.GRAY) // T5
            }
            Calendar.FRIDAY -> {
                buttons[5].setBackgroundColor(Color.GRAY) // T6
            }
            Calendar.SATURDAY -> {
                buttons[6].setBackgroundColor(Color.GRAY) // T7
            }
        }
        buttons[0].setOnClickListener {
            hideButtons()
            color()
            buttons[0].setTextColor(Color.WHITE)
             for (cn in CN) {
                    if (cn == 1) lich1.visibility = View.VISIBLE
                    if (cn == 2) lich2.visibility = View.VISIBLE
                    if (cn == 3) lich3.visibility = View.VISIBLE
                    if (cn == 4) lich4.visibility = View.VISIBLE
                    if (cn == 5) lich5.visibility = View.VISIBLE
             }
//            val intent = Intent(this, SelectSeatActivity::class.java)
//            startActivity(intent)
        }
        buttons[1].setOnClickListener {
            hideButtons()
            color()
            buttons[1].setTextColor(Color.WHITE)
            for (cn in T2) {
                if (cn == 1) lich1.visibility = View.VISIBLE
                if (cn == 2) lich2.visibility = View.VISIBLE
                if (cn == 3) lich3.visibility = View.VISIBLE
                if (cn == 4) lich4.visibility = View.VISIBLE
                if (cn == 5) lich5.visibility = View.VISIBLE
            }
//            val intent = Intent(this, SelectSeatActivity::class.java)
//            startActivity(intent)
        }
        buttons[2].setOnClickListener {
            hideButtons()
            color()
            buttons[2].setTextColor(Color.WHITE)
            for (cn in T3) {
                if (cn == 1) lich1.visibility = View.VISIBLE
                if (cn == 2) lich2.visibility = View.VISIBLE
                if (cn == 3) lich3.visibility = View.VISIBLE
                if (cn == 4) lich4.visibility = View.VISIBLE
                if (cn == 5) lich5.visibility = View.VISIBLE
            }
//            val intent = Intent(this, SelectSeatActivity::class.java)
//            startActivity(intent)
        }
        buttons[3].setOnClickListener {
            hideButtons()
            color()
            buttons[3].setTextColor(Color.WHITE)
            for (cn in T4) {
                if (cn == 1) lich1.visibility = View.VISIBLE
                if (cn == 2) lich2.visibility = View.VISIBLE
                if (cn == 3) lich3.visibility = View.VISIBLE
                if (cn == 4) lich4.visibility = View.VISIBLE
                if (cn == 5) lich5.visibility = View.VISIBLE
            }
//            val intent = Intent(this, SelectSeatActivity::class.java)
//            startActivity(intent)
        }
        buttons[4].setOnClickListener {
            hideButtons()
            color()
            buttons[4].setTextColor(Color.WHITE)
            for (cn in T5) {
                if (cn == 1) lich1.visibility = View.VISIBLE
                if (cn == 2) lich2.visibility = View.VISIBLE
                if (cn == 3) lich3.visibility = View.VISIBLE
                if (cn == 4) lich4.visibility = View.VISIBLE
                if (cn == 5) lich5.visibility = View.VISIBLE
            }
//            val intent = Intent(this, SelectSeatActivity::class.java)
//            startActivity(intent)
        }
        buttons[5].setOnClickListener {
            hideButtons()
            color()
            buttons[5].setTextColor(Color.WHITE)
            for (cn in T6) {
                if (cn == 1) lich1.visibility = View.VISIBLE
                if (cn == 2) lich2.visibility = View.VISIBLE
                if (cn == 3) lich3.visibility = View.VISIBLE
                if (cn == 4) lich4.visibility = View.VISIBLE
                if (cn == 5) lich5.visibility = View.VISIBLE
            }
//            val intent = Intent(this, SelectSeatActivity::class.java)
//            startActivity(intent)
        }
        buttons[6].setOnClickListener {
            hideButtons()
            color()
            buttons[6].setTextColor(Color.WHITE)
            for (cn in T7) {
                if (cn == 1) lich1.visibility = View.VISIBLE
                if (cn == 2) lich2.visibility = View.VISIBLE
                if (cn == 3) lich3.visibility = View.VISIBLE
                if (cn == 4) lich4.visibility = View.VISIBLE
                if (cn == 5) lich5.visibility = View.VISIBLE
            }
//            val intent = Intent(this, SelectSeatActivity::class.java)
//            startActivity(intent)
        }

        // Xử lý sự kiện click cho nút "Mua vé ngay"
        buyTicketButton.setOnClickListener {
            Toast.makeText(this, "Đặt vé cho $title thành công!", Toast.LENGTH_SHORT).show()
        }
        lich1.setOnClickListener {
            val intent = Intent(this, SelectSeatActivity::class.java)
            intent.putExtra("cinema", cinema)
            intent.putExtra("userEmail", iEmail)
            intent.putExtra("province", province)
            intent.putExtra("FILM_TITLE", title)
            intent.putExtra("FILM_DETAILS", details)
            intent.putExtra("FILM_POSTER_URL", posterUrl)
            intent.putExtra("LICH", lich1.text.toString())
            startActivity(intent)
        }
        lich2.setOnClickListener {
            val intent = Intent(this, SelectSeatActivity::class.java)
            intent.putExtra("cinema", cinema)
            intent.putExtra("userEmail", iEmail)
            intent.putExtra("province", province)
            intent.putExtra("FILM_TITLE", title)
            intent.putExtra("FILM_DETAILS", details)
            intent.putExtra("FILM_POSTER_URL", posterUrl)
            intent.putExtra("LICH", lich2.text.toString())
            startActivity(intent)
        }
        lich3.setOnClickListener {
            val intent = Intent(this, SelectSeatActivity::class.java)
            intent.putExtra("cinema", cinema)
            intent.putExtra("userEmail", iEmail)
            intent.putExtra("province", province)
            intent.putExtra("FILM_TITLE", title)
            intent.putExtra("FILM_DETAILS", details)
            intent.putExtra("FILM_POSTER_URL", posterUrl)
            intent.putExtra("LICH", lich3.text.toString())
            startActivity(intent)
        }
        lich4.setOnClickListener {
            val intent = Intent(this, SelectSeatActivity::class.java)
            intent.putExtra("cinema", cinema)
            intent.putExtra("userEmail", iEmail)
            intent.putExtra("province", province)
            intent.putExtra("FILM_TITLE", title)
            intent.putExtra("FILM_DETAILS", details)
            intent.putExtra("FILM_POSTER_URL", posterUrl)
            intent.putExtra("LICH", lich4.text.toString())
            startActivity(intent)
        }
        lich5.setOnClickListener {
            val intent = Intent(this, SelectSeatActivity::class.java)
            intent.putExtra("cinema", cinema)
            intent.putExtra("userEmail", iEmail)
            intent.putExtra("province", province)
            intent.putExtra("FILM_TITLE", title)
            intent.putExtra("FILM_DETAILS", details)
            intent.putExtra("FILM_POSTER_URL", posterUrl)
            intent.putExtra("LICH", lich5.text.toString())
            startActivity(intent)
        }
    }
    private fun hideButtons() {
        lich1.visibility = View.GONE
        lich2.visibility = View.GONE
        lich3.visibility = View.GONE
        lich4.visibility = View.GONE
        lich5.visibility = View.GONE
    }
    private fun color() {
        for (button in buttons) {
            button.setTextColor(Color.BLACK)
        }
    }
}
