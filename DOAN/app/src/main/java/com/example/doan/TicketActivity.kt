package com.example.doan

import android.annotation.SuppressLint
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.tabs.TabLayout
import androidx.viewpager2.widget.ViewPager2
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import java.time.LocalDate
import java.time.format.DateTimeFormatter

object giatri{
    var vau: String = ""
    var thoigian: String = ""
}
class TicketActivity : AppCompatActivity() {

    @SuppressLint("MissingInflatedId")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_ticket)

        val tabLayout: TabLayout = findViewById(R.id.tabLayout)
        val viewPager: ViewPager2 = findViewById(R.id.viewPager)
        giatri.vau = intent.getStringExtra("userEmail").toString()

        val adapter = TicketPagerAdapter(this)
        giatri.thoigian = "1"
        viewPager.adapter = adapter
        // Xử lý sự kiện khi nhấn nút quay lại
        val btnBack: ImageView = findViewById(R.id.btnBack)
        btnBack.setOnClickListener {
            finish()
        }


        tabLayout.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab?) {
                tab?.let {
                    // Kiểm tra tab nào được chọn lại bằng cách sử dụng `tab.position`
                    when (it.position) {
                        0 -> {
                            // Tab đầu tiên ("Vé đang đặt")
                            giatri.thoigian = "1"
                            viewPager.adapter = adapter

                        }

                        1 -> {
                            // Tab thứ hai ("Vé đã đặt")
                            giatri.thoigian = "0"
                            viewPager.adapter = adapter

                        }

                        else -> {
                            // Các tab khác (nếu có)
                        }
                    }
                }
            }

            override fun onTabUnselected(tab: TabLayout.Tab?) {

            }
            override fun onTabReselected(tab: TabLayout.Tab?) {
            }
        })
    }
}

class TicketPagerAdapter(activity: AppCompatActivity) : androidx.viewpager2.adapter.FragmentStateAdapter(activity) {
    override fun getItemCount(): Int = 1

    override fun createFragment(position: Int) = TicketListFragment.newInstance(false)
}

class TicketListFragment : androidx.fragment.app.Fragment() {

    private val ticketList = mutableListOf<Ticket>()
    private lateinit var ticketAdapter: TicketAdapter
    private lateinit var database: DatabaseReference

    companion object {
        fun newInstance(isHistory: Boolean) = TicketListFragment().apply {
            arguments = Bundle().apply { putBoolean("isHistory", isHistory) }
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?): View? {
        val view = inflater.inflate(R.layout.ticket_list, container, false)
        val recyclerView: RecyclerView = view.findViewById(R.id.recyclerView)
        recyclerView.layoutManager = LinearLayoutManager(context)


        // Khởi tạo adapter
        ticketAdapter = TicketAdapter(ticketList)
        recyclerView.adapter = ticketAdapter

        // Thêm vé mẫu vào danh sách
        addSampleTickets()

        return view
    }

    private fun addSampleTickets() {
        val currentDate = LocalDate.now() // Lấy ngày hiện tại
        val formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy") // Định dạng ngày/tháng/năm
        val formattedDate = currentDate.format(formatter)
        database = FirebaseDatabase.getInstance().getReference("Ticker")
        database.orderByChild("email").equalTo(giatri.vau)
            .addListenerForSingleValueEvent(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    if (snapshot.exists()) {
                        for (userSnapshot in snapshot.children) {
                            val g1 = userSnapshot.child("phim").getValue(String::class.java).toString()
                            val g2 = userSnapshot.child("ngaydat").getValue(String::class.java).toString()
                            val g3 = userSnapshot.child("ghe").getValue(String::class.java).toString()
                            val g4 = userSnapshot.child("lich").getValue(String::class.java).toString()
                            val g5 = userSnapshot.child("rap").getValue(String::class.java).toString()
                            val g6 = userSnapshot.child("tt").getValue(String::class.java).toString()

                            if(giatri.thoigian == "0"){
                                if(g6 == "Đã xác nhận")
                                ticketList.add(Ticket(movieName = g1, showTime = g2, lich = g4, ghe = g3, rap = g5))
                            }else{
                                if(g6 == "Chờ xác nhận")
                                ticketList.add(Ticket(movieName = g1, showTime = g2, lich = g4, ghe = g3, rap = g5))
                            }

//                            if(giatri.thoigian == "0"){
//                                val g1 = userSnapshot.child("phim").getValue(String::class.java).toString()
//                                val g2 = userSnapshot.child("ngaydat").getValue(String::class.java).toString()
//                                val g3 = userSnapshot.child("ghe").getValue(String::class.java).toString()
//                                val g4 = userSnapshot.child("lich").getValue(String::class.java).toString()
//                                val g5 = userSnapshot.child("rap").getValue(String::class.java).toString()
//                                ticketList.add(
//                                    Ticket(movieName = g1, showTime = g2, lich = g4, ghe = g3, rap = g5)
//                                )}else{
//                                val g0 = userSnapshot.child("ngaydat").getValue(String::class.java)
//                                if (g0 != null) {
//                                    if(g0 >= formattedDate){
//                                        val g1 = userSnapshot.child("phim").getValue(String::class.java).toString()
//                                        val g2 = userSnapshot.child("ngaydat").getValue(String::class.java).toString()
//                                        val g3 = userSnapshot.child("ghe").getValue(String::class.java).toString()
//                                        val g4 = userSnapshot.child("lich").getValue(String::class.java).toString()
//                                        val g5 = userSnapshot.child("rap").getValue(String::class.java).toString()
//                                        ticketList.add(
//                                            Ticket(movieName = g1, showTime = g2, lich = g4, ghe = g3, rap = g5)
//                                        )}
//                                }
//                            }

                        }
                    }
                    ticketAdapter.notifyDataSetChanged()
                }

                override fun onCancelled(error: DatabaseError) {
                }
            })

    }
}


class TicketAdapter(private val tickets: List<Ticket>) : RecyclerView.Adapter<TicketViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TicketViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.ticket_item, parent, false)
        return TicketViewHolder(view)
    }

    override fun onBindViewHolder(holder: TicketViewHolder, position: Int) {
        val ticket = tickets[position]
        holder.bind(ticket)
    }

    override fun getItemCount(): Int = tickets.size
}

class TicketViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {

    private val ticketTitle: TextView = itemView.findViewById(R.id.ticketTitle)
    private val ticketDate: TextView = itemView.findViewById(R.id.ticketDate)
    private val ticketlich: TextView = itemView.findViewById(R.id.ticketlich)
    private val ticketghe: TextView = itemView.findViewById(R.id.ticketghe)
    private val ticketrap: TextView = itemView.findViewById(R.id.ticketrap)

    fun bind(ticket: Ticket) {
        ticketTitle.text = ticket.movieName
        ticketDate.text = ticket.showTime
        ticketlich.text = ticket.lich
        ticketghe.text = ticket.ghe
        ticketrap.text = ticket.rap

    }
}
data class Ticket(
    val movieName: String = "",
    val showTime: String = "",
    val lich: String = "",
    val ghe: String = "",
    val rap: String = ""

)
