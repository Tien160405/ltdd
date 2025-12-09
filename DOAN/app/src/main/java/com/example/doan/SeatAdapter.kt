package com.example.doan

import android.content.Context
import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.TextView

class SeatAdapter(private val context: Context, private val seats: List<String>) : BaseAdapter() {
    private val selectedSeats = mutableSetOf<String>() // Danh sách ghế được chọn
    private val disabledSeats = mutableSetOf<String>()

    override fun getCount(): Int = seats.size
    override fun getItem(position: Int): Any = seats[position]
    override fun getItemId(position: Int): Long = position.toLong()
    fun disableSeats(seatsToDisable: List<String>) {
        disabledSeats.addAll(seatsToDisable)
        notifyDataSetChanged() // Cập nhật giao diện
    }

    override fun getView(position: Int, convertView: View?, parent: ViewGroup?): View {
        val view = convertView ?: LayoutInflater.from(context).inflate(R.layout.item_seat, parent, false)
        val tvSeat = view.findViewById<TextView>(R.id.tvSeat)
        var ghe: Int = 0
        val seat = seats[position]
        tvSeat.text = seat

        // Kiểm tra ghế có được chọn không để đổi màu
        if (selectedSeats.contains(seat)) {
            tvSeat.setBackgroundColor(Color.parseColor("#D32F2F")) // Màu đỏ gạch
            tvSeat.setTextColor(Color.WHITE)
        } else if (disabledSeats.contains(seat)) {
            tvSeat.setBackgroundColor(Color.BLACK)
            tvSeat.isEnabled = false
        } else {
            tvSeat.setBackgroundColor(Color.LTGRAY) // Màu xám mặc định
            tvSeat.setTextColor(Color.BLACK)
            tvSeat.isEnabled = true
        }

        return view
    }

    // Hàm chọn/bỏ chọn ghế
    fun toggleSeatSelection(seat: String) {
        if (disabledSeats.contains(seat)) {
            return
        }
        if (selectedSeats.contains(seat)) {
            selectedSeats.remove(seat) // Bỏ chọn nếu đã chọn trước đó
        } else {
            selectedSeats.add(seat) // Chọn ghế mới
        }
        notifyDataSetChanged() // Cập nhật giao diện
    }

    fun getSelectedSeats(): Set<String> {
        return selectedSeats
    }
}
