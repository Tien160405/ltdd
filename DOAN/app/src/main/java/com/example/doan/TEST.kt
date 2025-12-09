//package com.example.doan
//
//import android.os.Bundle
//import android.view.LayoutInflater
//import android.view.View
//import android.view.ViewGroup
//import android.widget.Button
//import android.widget.ImageView
//import android.widget.TextView
//import androidx.appcompat.app.AppCompatActivity
//import androidx.recyclerview.widget.LinearLayoutManager
//import androidx.recyclerview.widget.RecyclerView
//import com.bumptech.glide.Glide
//
//class TEST : AppCompatActivity() {
//
//    private lateinit var recyclerView: RecyclerView
//    private lateinit var filmAdapter: FilmAdapter
//    private val filmList = mutableListOf<Film>()
//
//    override fun onCreate(savedInstanceState: Bundle?) {
//        super.onCreate(savedInstanceState)
//        setContentView(R.layout.test)
//
//        recyclerView = findViewById(R.id.recyclerView)
//        filmAdapter = FilmAdapter(filmList)
//        recyclerView.layoutManager = LinearLayoutManager(this)
//        recyclerView.adapter = filmAdapter
//
//        // Thêm dữ liệu mẫu vào danh sách phim
//        loadFilms()
//    }
//
//    private fun loadFilms() {
//        // Dữ liệu mẫu với URL hình ảnh
//        filmList.add(Film("QUỶ NHẬP TRÀNG", "Thời lượng: 120 Phút", "Khởi chiếu: 07/03/2025", "Thể loại: Thriller/Criminal/Horror", "Đạo diễn: Chưa cập nhật", "Diễn viên: Chưa cập nhật", "https://hinhanhonline.com/Hinhanh/images12/AnhAL/hinh-nen-dien-thoai-82.jpg"))
//        filmList.add(Film("BÍ MẬT CỦA THÁNH ĐỊA", "Thời lượng: 90 Phút", "Khởi chiếu: 15/03/2025", "Thể loại: Adventure/Fantasy", "Đạo diễn: Chưa cập nhật", "Diễn viên: Chưa cập nhật", "https://hinhanhonline.com/Hinhanh/images12/AnhAL/hinh-nen-dien-thoai-82.jpg"))
//        filmList.add(Film("ĐÊM TỐI BÍ ẨN", "Thời lượng: 105 Phút", "Khởi chiếu: 01/04/2025", "Thể loại: Horror/Mystery", "Đạo diễn: Chưa cập nhật", "Diễn viên: Chưa cập nhật", "https://hinhanhonline.com/Hinhanh/images12/AnhAL/hinh-nen-dien-thoai-82.jpg"))
//        filmList.add(Film("HÀNH TRÌNH VỀ MIỀN ĐẤT HẸN", "Thời lượng: 115 Phút", "Khởi chiếu: 20/04/2025", "Thể loại: Drama/Romance", "Đạo diễn: Chưa cập nhật", "Diễn viên: Chưa cập nhật", "https://hinhanhonline.com/Hinhanh/images12/AnhAL/hinh-nen-dien-thoai-82.jpg"))
//        filmAdapter.notifyDataSetChanged()
//    }
//}
//
//data class Film(
//    val title: String,
//    val duration: String,
//    val releaseDate: String,
//    val genre: String,
//    val director: String,
//    val cast: String,
//    val posterUrl: String
//)
//
//class FilmAdapter(private val films: List<Film>) : RecyclerView.Adapter<FilmAdapter.FilmViewHolder>() {
//
//    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FilmViewHolder {
//        val view = LayoutInflater.from(parent.context).inflate(R.layout.movie_card, parent, false)
//        return FilmViewHolder(view)
//    }
//
//    override fun onBindViewHolder(holder: FilmViewHolder, position: Int) {
//        val film = films[position]
//        holder.bind(film)
//    }
//
//    override fun getItemCount(): Int = films.size
//
//    class FilmViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
//        private val moviePoster: ImageView = itemView.findViewById(R.id.moviePoster)
//        private val movieTitle: TextView = itemView.findViewById(R.id.movieTitle)
//        private val movieDuration: TextView = itemView.findViewById(R.id.movieDuration)
//        private val movieReleaseDate: TextView = itemView.findViewById(R.id.movieReleaseDate)
//        private val movieGenre: TextView = itemView.findViewById(R.id.movieGenre)
//        private val movieDirector: TextView = itemView.findViewById(R.id.movieDirector)
//        private val movieCast: TextView = itemView.findViewById(R.id.movieCast)
//        private val buyTicketButton: Button = itemView.findViewById(R.id.buyTicketButton)
//
//        fun bind(film: Film) {
//            movieTitle.text = film.title
//            movieDuration.text = film.duration
//            movieReleaseDate.text = film.releaseDate
//            movieGenre.text = film.genre
//            movieDirector.text = film.director
//            movieCast.text = film.cast
//            Glide.with(itemView.context)
//                .load(film.posterUrl) // Thay thế bằng URL hoặc ID hình ảnh
//                .into(moviePoster)
//            // Thêm hành động cho nút mua vé
//            buyTicketButton.setOnClickListener {
//                // Xử lý khi nút được nhấn
//            }
//        }
//    }
//}