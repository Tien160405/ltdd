package com.example.doan

import android.annotation.SuppressLint
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.util.Log
import android.view.Gravity
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import java.time.LocalDate
import java.time.format.DateTimeFormatter

class ConfirmActivity : AppCompatActivity() {
    private lateinit var database: DatabaseReference
    private lateinit var databaseticker: DatabaseReference
    private var tenn: String = ""
    private lateinit var iEmail: String
    private lateinit var formattedDate: String
    private lateinit var title: String
    private lateinit var lich: String
    private lateinit var ghe: String
    private lateinit var cinema: String
    private var gia: Int = 0

    @SuppressLint("MissingInflatedId")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_confirm)

        val btnBack: ImageView = findViewById(R.id.btnBack)
        btnBack.setOnClickListener {
            finish()
        }
        val btnConfirm = findViewById<Button>(R.id.btnConfirm)
        val txtMovieName = findViewById<TextView>(R.id.txtMovieName)
        val txtShowTime = findViewById<TextView>(R.id.txtShowTime)
        val txtCinema = findViewById<TextView>(R.id.txtCinema)
        val txtSeats = findViewById<TextView>(R.id.txtSeats)
        val txtPrice = findViewById<TextView>(R.id.txtPrice)
        val txtEmail = findViewById<TextView>(R.id.txtEmail)
        val txtPhoneNumber = findViewById<TextView>(R.id.txtPhoneNumber)
        val txtMovieTitle = findViewById<TextView>(R.id.txtMovieTitle)
        val txtRoom = findViewById<TextView>(R.id.txtRoom)
        val txtTransactionFee = findViewById<TextView>(R.id.txtTransactionFee)
        val btnprice = findViewById<TextView>(R.id.btnprice)
        // Nhận dữ liệu từ Intent
        val movieName = intent.getStringExtra("movieName") ?: "Không xác định"
        val showTime = intent.getStringExtra("showTime") ?: ""
        cinema = intent.getStringExtra("cinema") ?: "Không xác định"
        val seats = intent.getStringExtra("seats") ?: ""
        val price = intent.getIntExtra("totalPrice", 0)
        title = intent.getStringExtra("FILM_TITLE")?: ""
        lich = intent.getStringExtra("LICH")?: ""
        ghe = intent.getStringExtra("Ghe")?: ""
        iEmail = intent.getStringExtra("userEmail")?: ""
        val details = intent.getStringExtra("FILM_DETAILS")
        val posterUrl = intent.getStringExtra("FILM_POSTER_URL")
        val province = intent.getStringExtra("province") ?: "Không xác định"
        val currentDate = LocalDate.now()
        val formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy") // Định dạng ngày
        formattedDate = currentDate.format(formatter)


        databaseticker = FirebaseDatabase.getInstance().reference.child("Ticker")
        database = FirebaseDatabase.getInstance().getReference("Users")
        database.orderByChild("email").equalTo(iEmail)
            .addListenerForSingleValueEvent(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    if (snapshot.exists()) {
                        for (userSnapshot in snapshot.children) {
                            val name = userSnapshot.child("name").getValue(String::class.java)
                            txtMovieName.text = "Tên: $name"
                            tenn = name ?: ""

                        }
                    } else {
                        Toast.makeText(applicationContext, "Không tìm thấy thông tin!", Toast.LENGTH_SHORT).show()
                    }
                }

                override fun onCancelled(error: DatabaseError) {
                    Toast.makeText(applicationContext, "Lỗi khi lấy dữ liệu!", Toast.LENGTH_SHORT).show()
                }
            })
        // Hiển thị thông tin trên giao diện


        txtEmail.text = "Email: $iEmail"
        txtPhoneNumber.text = "Ngày đặt vé: $formattedDate"

        txtMovieTitle.text = "Phim: $title"
        txtRoom.text = "Vị trí ghế: $ghe"
        txtShowTime.text = "Suất chiếu: $lich"
        txtCinema.text = "Rạp: $cinema"
        txtSeats.text = "Địa điểm: $province"

        gia = price + 2000
        txtPrice.text = "Giá vé: 50.000đ"
        btnprice.text = "Tổng tiền: $gia đ"



        btnConfirm.setOnClickListener {
            Log.d("CinemaInfo", tenn)
            showPaymentOptions()
            //saveUserToDatabase(tenn,iEmail,formattedDate,title,lich, ghe,cinema, gia.toString())
            //Toast.makeText(this, "Thanh toán thành công!", Toast.LENGTH_LONG).show()
            //finish() // Đóng activity sau khi xác nhận
//            showPaymentOptions()
        }
    }
    private fun saveUserToDatabase(ten: String, email: String, ngaydat: String, phim: String, lich: String, ghe: String, rap: String, gia: String) {
        val userId = databaseticker.push().key // Tạo ID ngẫu nhiên
        var tt = ""
        tt = if(ten == "admin")
            "Đã xác nhận"
        else
            "Chờ xác nhận"
        val user = items(ten, email, ngaydat, phim, lich, ghe, rap, gia, tt)

        if (userId != null) {
            databaseticker.child(userId).setValue(user)
                .addOnSuccessListener {
                    if(ten != "admin"){
                    val emailBody = """
                    Chào $ten,
                    
                    Cảm ơn bạn đã đăng ký vé xem phim! Dưới đây là thông tin đặt vé của bạn:
                    
                    Phim: $phim
                    Ngày đặt: $ngaydat
                    Lịch: $lich
                    Ghế: $ghe
                    Rạp: $rap
                    Giá: $gia
                    Trạng thái: $tt
                   
                    Xin cảm ơn!
                    """.trimIndent()
                    sendVerificationEmail(email,emailBody)}

                    Toast.makeText(this, "Đăng ký thành công!", Toast.LENGTH_SHORT).show()
                    finish()
                }
                .addOnFailureListener {
                    Toast.makeText(this, "Đăng ký thất bại!", Toast.LENGTH_SHORT).show()
                }
        }
    }

    private fun showPaymentOptions() {
        val dialog = AlertDialog.Builder(this).create()

        // Tạo layout cha
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(50, 50, 50, 50)
            gravity = Gravity.CENTER
        }

        // Tiêu đề căn giữa
        val title1 = TextView(this).apply {
            text = "Bạn xác nhận đặt vé?"
            textSize = 20f
            setTypeface(null, Typeface.BOLD)
            gravity = Gravity.CENTER
            setTextColor(Color.BLACK)
            setPadding(0, 0, 0, 40)
        }

        // Nút "Xác nhận đặt vé"
        val confirmBtn = Button(this).apply {
            text = "Xác nhận đặt vé"
            setOnClickListener {
                // xử lý xác nhận
                saveUserToDatabase(tenn,iEmail,formattedDate, title,lich, ghe,cinema, gia.toString())

                dialog.dismiss()
                finish()
            }
        }

        // Nút "Quay lại"
        val cancelBtn = Button(this).apply {
            text = "Quay lại"
            setOnClickListener {
                dialog.dismiss()
            }
        }

        // Add view vào layout
        layout.addView(title1)
        layout.addView(confirmBtn)
        layout.addView(cancelBtn)

        // Set custom view
        dialog.setView(layout)
        dialog.show()
    }


//    private fun showPaymentOptions() {
//        val paymentMethods = arrayOf("Tài khoản ngân hàng", "Thanh toán tiền mặt")
//        val builder = AlertDialog.Builder(this)
//        builder.setTitle("Chọn phương thức thanh toán")
//        builder.setItems(paymentMethods) { _, which ->
//            Toast.makeText(this, "Bạn đã chọn: ${paymentMethods[which]}", Toast.LENGTH_SHORT).show()
//        }
//        builder.show()
//    }



    private fun sendVerificationEmail(email: String, info: String) {
        database.orderByChild("email").equalTo(email)
            .addListenerForSingleValueEvent(object : ValueEventListener {
                @SuppressLint("SuspiciousIndentation")
                override fun onDataChange(snapshot: DataSnapshot) {
                    if (snapshot.exists()) {
                        Thread {
                            try {
                                val sender = GMailSender(
                                    "trannhatluan2k1@gmail.com", // Gmail của bạn
                                    "oavn gbra wuji tpgs" // App Password
                                )
                                sender.sendMail(
                                    email,
                                    "Vé xem film của bạn",
                                    info
                                )
                            } catch (e: Exception) {
                                e.printStackTrace()
                            }
                        }.start()


                    }
                }

                override fun onCancelled(error: DatabaseError) {
                    Toast.makeText(applicationContext, "Lỗi khi lấy dữ liệu!", Toast.LENGTH_SHORT).show()
                }
            })
    }
}
data class items(
    val ten: String = "",
    val email: String = "",
    val ngaydat: String = "",
    val phim: String = "",
    val lich: String = "",
    val ghe: String = "",
    val rap: String = "",
    val gia: String = "",
    val tt: String = "Chờ xác nhận"
)