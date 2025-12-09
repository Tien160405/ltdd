package com.example.doan

import android.annotation.SuppressLint
import android.content.Intent
import android.graphics.Typeface
import android.os.Bundle
import android.os.Handler
import android.os.Looper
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
import androidx.viewpager2.widget.ViewPager2
import com.bumptech.glide.Glide
import com.google.firebase.database.*

object cinemas {
    var userName: String = ""
    var iEmail: String = ""
    var province: String = ""
}

class FilmActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var filmAdapter: FilmAdapter
    private lateinit var viewPager: ViewPager2
    private lateinit var filma: Button
    private lateinit var filmb: Button
    private lateinit var underline1: View
    private lateinit var underline2: View
    private val filmList = mutableListOf<Film>()
    private lateinit var posterAdapter: PosterAdapter
    private val handler = Handler(Looper.getMainLooper())
    private var currentPage = 0
    private val delay: Long = 3000
    private lateinit var database: DatabaseReference

    @SuppressLint("MissingInflatedId")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_film)

        viewPager = findViewById(R.id.viewPager)
        recyclerView = findViewById(R.id.recyclerView)
        filma = findViewById(R.id.button1)
        filmb = findViewById(R.id.button2)
        underline1 = findViewById(R.id.underline1)
        underline2 = findViewById(R.id.underline2)

        filmAdapter = FilmAdapter(filmList)
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = filmAdapter

        cinemas.iEmail = intent.getStringExtra("userEmail").toString()
        cinemas.province = intent.getStringExtra("province") ?: "Không xác định"
        val cinema = intent.getStringExtra("cinema") ?: "Không xác định"
        cinemas.userName = cinema

        val btnBack: ImageView = findViewById(R.id.btnBack)
        btnBack.setOnClickListener {
            finish()
        }

        database = FirebaseDatabase.getInstance().reference.child("Films")

        val posterImages = listOf(
            "https://hinhanhonline.com/Hinhanh/images12/AnhAL/hinh-nen-dien-thoai-82.jpg",
            "https://cdn11.dienmaycholon.vn/filewebdmclnew/public/userupload/files/Image%20FP_2024/avatar-cute-3.jpg",
            "https://anhcute.net/wp-content/uploads/2024/12/cropped-anh-shin-cau-be-but-chi-ngau.jpeg"
        )

        posterAdapter = PosterAdapter(posterImages)
        viewPager.adapter = posterAdapter
        startAutoScroll()

        fetchEventsFromFirebase()

        filma.setOnClickListener {
            filmList.clear()
            fetchEventsFromFirebase()
            updateTabUI(isFirstSelected = true)
        }

        filmb.setOnClickListener {
            filmList.clear()
            fetchEventsFromFirebase()
            updateTabUI(isFirstSelected = false)
        }

        updateTabUI(isFirstSelected = true) // Mặc định tab đầu tiên được chọn
    }

    private fun updateTabUI(isFirstSelected: Boolean) {
        if (isFirstSelected) {
            underline1.visibility = View.VISIBLE
            underline2.visibility = View.INVISIBLE
            filma.setTypeface(null, Typeface.BOLD)
            filmb.setTypeface(null, Typeface.NORMAL)
        } else {
            underline1.visibility = View.INVISIBLE
            underline2.visibility = View.VISIBLE
            filma.setTypeface(null, Typeface.NORMAL)
            filmb.setTypeface(null, Typeface.BOLD)
        }
    }

    private fun startAutoScroll() {
        handler.postDelayed(object : Runnable {
            override fun run() {
                currentPage = (currentPage + 1) % posterAdapter.itemCount
                viewPager.setCurrentItem(currentPage, true)
                handler.postDelayed(this, delay)
            }
        }, delay)
    }

    override fun onDestroy() {
        super.onDestroy()
        handler.removeCallbacksAndMessages(null)
    }

    private fun fetchEventsFromFirebase() {
        database.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                filmList.clear()

                for (eventSnapshot in snapshot.children) {
                    val name = eventSnapshot.child("name").getValue(String::class.java) ?: ""
                    val days = eventSnapshot.child("releaseDate").getValue(String::class.java) ?: ""
                    val imageUrl = eventSnapshot.child("url").getValue(String::class.java) ?: ""
                    val time = eventSnapshot.child("duration").getValue(String::class.java) ?: ""
                    val type = eventSnapshot.child("genre").getValue(String::class.java) ?: ""
                    val directors = eventSnapshot.child("director").getValue(String::class.java) ?: ""
                    val filmsss = Film(name, "Thời lượng: $time", "Khởi chiếu: $days", "Thể loại: $type", "Đạo diễn: $directors", imageUrl)
                    filmList.add(filmsss)
                }

                filmList.reverse()
                filmAdapter.notifyDataSetChanged()
            }

            override fun onCancelled(error: DatabaseError) {
                Toast.makeText(this@FilmActivity, "Lỗi tải dữ liệu!", Toast.LENGTH_SHORT).show()
            }
        })
    }
}

data class Film(
    val title: String,
    val duration: String,
    val releaseDate: String,
    val genre: String,
    val director: String,
    val posterUrl: String
)

class FilmAdapter(private val films: List<Film>) : RecyclerView.Adapter<FilmAdapter.FilmViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FilmViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.film_list, parent, false)
        return FilmViewHolder(view)
    }

    override fun onBindViewHolder(holder: FilmViewHolder, position: Int) {
        val film = films[position]
        holder.bind(film)
        holder.itemView.findViewById<Button>(R.id.buyTicketButton).setOnClickListener {
            val context = holder.itemView.context
            val intent = if (cinemas.userName != "Không xác định") {
                Intent(context, BookingActivity::class.java)
            } else {
                Intent(context, SelectProvinceActivity::class.java)
            }

            intent.putExtra("cinema", cinemas.userName)
            intent.putExtra("FILM_TITLE", film.title)
            intent.putExtra("province", cinemas.province)
            intent.putExtra("userEmail", cinemas.iEmail)
            intent.putExtra("FILM_DETAILS", " ${film.duration}\n ${film.releaseDate}\n ${film.genre}\n ${film.director}")
            intent.putExtra("FILM_POSTER_URL", film.posterUrl)

            context.startActivity(intent)
        }
    }

    override fun getItemCount(): Int = films.size

    class FilmViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val moviePoster: ImageView = itemView.findViewById(R.id.moviePoster)
        private val movieTitle: TextView = itemView.findViewById(R.id.movieTitle)
        private val movieDuration: TextView = itemView.findViewById(R.id.movieDuration)
        private val movieReleaseDate: TextView = itemView.findViewById(R.id.movieReleaseDate)
        private val movieGenre: TextView = itemView.findViewById(R.id.movieGenre)
        private val movieDirector: TextView = itemView.findViewById(R.id.movieDirector)

        fun bind(film: Film) {
            movieTitle.text = film.title
            movieDuration.text = film.duration
            movieReleaseDate.text = film.releaseDate
            movieGenre.text = film.genre
            movieDirector.text = film.director

            Glide.with(itemView.context)
                .load(film.posterUrl)
                .into(moviePoster)
        }
    }
}

class PosterAdapter(private val images: List<String>) : RecyclerView.Adapter<PosterAdapter.PosterViewHolder>() {
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PosterViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.poster_item, parent, false)
        return PosterViewHolder(view)
    }

    override fun onBindViewHolder(holder: PosterViewHolder, position: Int) {
        Glide.with(holder.itemView.context)
            .load(images[position])
            .into(holder.posterImage)
    }

    override fun getItemCount(): Int = images.size

    class PosterViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val posterImage: ImageView = itemView.findViewById(R.id.posterImage)
    }
}
