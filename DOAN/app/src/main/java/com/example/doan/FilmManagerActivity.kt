package com.example.doan

import android.annotation.SuppressLint
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import com.google.gson.Gson

class FilmManagerActivity : AppCompatActivity() {

    private lateinit var editTextFilmName: EditText
    private lateinit var editTextDuration: EditText
    private lateinit var editTextReleaseDate: EditText
    private lateinit var editTextGenre: EditText
    private lateinit var editTextDirector: EditText
    private lateinit var editTextFilmmage: EditText
    private lateinit var buttonAddCinema: Button
    private lateinit var buttonAddFilm: Button
    private lateinit var recyclerViewCinemas: RecyclerView
    private lateinit var cinemaAdapter: CinemaAdapter
    private lateinit var database: DatabaseReference


    private val filmList = ArrayList<Film>() // Danh sách phim

    @SuppressLint("MissingInflatedId")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_film_manager)

        // Ánh xạ View
        editTextFilmName = findViewById(R.id.editTextFilmName)
        editTextDuration = findViewById(R.id.editTextDuration)
        editTextReleaseDate = findViewById(R.id.editTextReleaseDate)
        editTextGenre = findViewById(R.id.editTextGenre)
        editTextDirector = findViewById(R.id.editTextDirector)
        buttonAddCinema = findViewById(R.id.buttonAddCinema)
        buttonAddFilm = findViewById(R.id.buttonAddfilm)
        recyclerViewCinemas = findViewById(R.id.recyclerViewCinemas)
        editTextFilmmage = findViewById(R.id.editTextFilmmage)

        database = FirebaseDatabase.getInstance().reference.child("Films")

        cinemaAdapter = CinemaAdapter()
        recyclerViewCinemas.adapter = cinemaAdapter
        recyclerViewCinemas.layoutManager = LinearLayoutManager(this)

        // Thêm rạp chiếu
        buttonAddCinema.setOnClickListener {
            cinemaAdapter.addCinema()
        }

        // Thêm phim
        buttonAddFilm.setOnClickListener {
            addFilm()
        }
    }

    private fun addFilm() {
        val name = editTextFilmName.text.toString().trim()
        val duration = editTextDuration.text.toString().trim()
        val releaseDate = editTextReleaseDate.text.toString().trim()
        val genre = editTextGenre.text.toString().trim()
        val director = editTextDirector.text.toString().trim()
        val image = editTextFilmmage.text.toString().trim()

        if (name.isEmpty() || duration.isEmpty() || releaseDate.isEmpty() || genre.isEmpty() || director.isEmpty() || image.isEmpty()) {
            Log.e("FilmManager", "Lỗi: Vui lòng nhập đầy đủ thông tin!")
            return
        }

        val film = Film(name,image, duration, releaseDate, genre, director, cinemaAdapter.getCinemas())
        //filmList.add(film)
        val filmId = database.push().key
        if (filmId != null) {
            database.child(filmId).setValue(film)
                .addOnSuccessListener {
                    Toast.makeText(this, "Đã thêm phim!", Toast.LENGTH_SHORT).show()
                    clearInputFields()
                }
                .addOnFailureListener {
                    Toast.makeText(this, "Thêm phim thất bại!", Toast.LENGTH_SHORT).show()
                }
        }

        // Chuyển danh sách phim thành JSON
        val json = Gson().toJson(filmList)
        Log.d("FilmManager", "📄 JSON Phim: $json")
    }
    private fun clearInputFields() {
        editTextFilmName.setText("")
        editTextDuration.setText("")
        editTextReleaseDate.setText("")
        editTextGenre.setText("")
        editTextDirector.setText("")
        editTextFilmmage.setText("")
    }

    // Lớp Film để lưu dữ liệu phim
    data class Film(
        val name: String = "",
        val URL: String = "",
        val duration: String = "",
        val releaseDate: String = "",
        val genre: String = "",
        val director: String = "",
        val cinemas: List<Cinema> = emptyList()
    )
}
