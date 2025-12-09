package com.example.doan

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

class EventManagementActivity : AppCompatActivity() {
    private lateinit var recyclerView: RecyclerView
    private lateinit var eventAdapter: EventadminAdapter
    private val eventList = mutableListOf<Event>()
    private lateinit var database: DatabaseReference

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.event_management_activity)

        recyclerView = findViewById(R.id.recyclerViewEvents)
        recyclerView.layoutManager = LinearLayoutManager(this)
        // Khởi tạo Firebase Database
        database = FirebaseDatabase.getInstance().reference.child("Event")
        // Tạo dữ liệu mẫu
        loadEventData()

        // Khởi tạo Adapter
        eventAdapter = EventadminAdapter(eventList, ::editEvent, ::deleteEvent)
        recyclerView.adapter = eventAdapter

        findViewById<Button>(R.id.btnUpdateEvent).setOnClickListener {
            addEvent()
        }
    }

    private fun addEvent() {
        val title = findViewById<EditText>(R.id.edtEventTitle).text.toString()
        val date = findViewById<EditText>(R.id.edtEventDate).text.toString()
        val location = findViewById<EditText>(R.id.edtEventLocation).text.toString()
        val imageUrl = findViewById<EditText>(R.id.edtEventImage).text.toString()

        if (title.isNotEmpty() && date.isNotEmpty() && location.isNotEmpty()) {
            saveUserToDatabase(title,date,location,imageUrl)
            Toast.makeText(this, "Đã thêm sự kiện!", Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(this, "Vui lòng nhập đầy đủ thông tin!", Toast.LENGTH_SHORT).show()
        }
    }

    private fun editEvent(event: Event) {
        Toast.makeText(this, "Chỉnh sửa: ${event.title}", Toast.LENGTH_SHORT).show()
        // TODO: Mở dialog hoặc màn hình chỉnh sửa chi tiết
    }

    private fun deleteEvent(event: Event) {
        val eventRef = database.orderByChild("title").equalTo(event.title)

        eventRef.addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                for (eventSnapshot in snapshot.children) {
                    eventSnapshot.ref.removeValue()
                }
                // Xóa khỏi danh sách hiển thị
                eventList.remove(event)
                eventAdapter.updateList(eventList)

                Toast.makeText(this@EventManagementActivity, "Đã xóa sự kiện!", Toast.LENGTH_SHORT).show()
            }
            override fun onCancelled(error: DatabaseError) {
                Toast.makeText(this@EventManagementActivity, "Lỗi khi xóa!", Toast.LENGTH_SHORT).show()
            }
        })
    }


    private fun saveUserToDatabase(title: String, days: String, pot: String, image: String) {
        val eventId = database.push().key // Tạo ID ngẫu nhiên
        val event = Eventadmin(title, days, pot, image)

        if (eventId != null) {
            database.child(eventId).setValue(event)
                .addOnSuccessListener {
                    Toast.makeText(this, "Đăng ký thành công!", Toast.LENGTH_SHORT).show()
                    findViewById<EditText>(R.id.edtEventTitle).setText("")
                    findViewById<EditText>(R.id.edtEventDate).setText("")
                    findViewById<EditText>(R.id.edtEventLocation).setText("")
                    findViewById<EditText>(R.id.edtEventImage).setText("")
                //finish()
                }
                .addOnFailureListener {
                    Toast.makeText(this, "Đăng ký thất bại!", Toast.LENGTH_SHORT).show()
                }
        }
    }
    private fun loadEventData() {
        database.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                eventList.clear()

                for (userSnapshot in snapshot.children) {
                    val title = userSnapshot.child("title").getValue(String::class.java) ?: ""
                    val days = userSnapshot.child("days").getValue(String::class.java) ?: ""
                    val pot = userSnapshot.child("pot").getValue(String::class.java) ?: ""

                    val events = Event(title, days, "",pot)
                    eventList.add(events)
                }
                eventList.reverse()
                eventAdapter.updateList(eventList) // Cập nhật RecyclerView
            }

            override fun onCancelled(error: DatabaseError) {
                Toast.makeText(this@EventManagementActivity, "Lỗi tải dữ liệu!", Toast.LENGTH_SHORT).show()
            }
        })
    }

}
data class Eventadmin(
    val title: String = "",
    val days: String = "",
    val pot: String = "",
    val image: String = ""
)

