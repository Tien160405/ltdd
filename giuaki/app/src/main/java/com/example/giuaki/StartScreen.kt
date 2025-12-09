package com.example.giuaki

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import coil.compose.rememberAsyncImagePainter
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

data class Product(
    val id: String = "",
    val name: String = "",
    val category: String = "",
    val price: String = "",
    val imageUrl: String = ""
)

@Composable
fun HomeScreen(navController: NavHostController) {
    val context = LocalContext.current
    val firestore = FirebaseFirestore.getInstance()

    var products by remember { mutableStateOf(listOf<Product>()) }

    // Load dữ liệu từ Firestore
    LaunchedEffect(Unit) {
        firestore.collection("products").addSnapshotListener { snapshot, _ ->
            if (snapshot != null) {
                products = snapshot.documents.mapNotNull { doc ->
                    doc.toObject(Product::class.java)?.copy(id = doc.id)
                }
            }
        }
    }

    var name by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("") }
    var price by remember { mutableStateOf("") }
    var imageUrl by remember { mutableStateOf("") }

    var editingId by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF85C48D))
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // --- HEADER ---
        Text(
            text = "TRÀ SỮA PHÚC LONG",
            style = TextStyle(
                fontSize = 38.sp,
                color = Color(0xFFFFFDFB),
                fontWeight = FontWeight.Bold,
                letterSpacing = 5.sp,
                textAlign = TextAlign.Center
            )
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = "Quản lý sản phẩm",
            fontSize = 20.sp,
            fontWeight = FontWeight.Medium,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(20.dp))

        // --- FORM ---
        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("Tên sản phẩm") },
            modifier = Modifier.fillMaxWidth(),
            colors = TextFieldDefaults.colors(
                focusedContainerColor = Color.White,
                unfocusedContainerColor = Color.White,
                focusedIndicatorColor = Color(0xFF2A5B18),
                unfocusedIndicatorColor = Color(0xFF265618)
            )
        )
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value = category,
            onValueChange = { category = it },
            label = { Text("Loại sản phẩm") },
            modifier = Modifier.fillMaxWidth(),
            colors = TextFieldDefaults.colors(
                focusedContainerColor = Color.White,
                unfocusedContainerColor = Color.White,
                focusedIndicatorColor = Color(0xFF32730E),
                unfocusedIndicatorColor = Color(0xFF2B7019)
            )
        )
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value = price,
            onValueChange = { price = it },
            label = { Text("Giá sản phẩm") },
            modifier = Modifier.fillMaxWidth(),
            colors = TextFieldDefaults.colors(
                focusedContainerColor = Color.White,
                unfocusedContainerColor = Color.White,
                focusedIndicatorColor = Color(0xFF387215),
                unfocusedIndicatorColor = Color(0xFF327914)
            )
        )
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value = imageUrl,
            onValueChange = { imageUrl = it },
            label = { Text("Link hình ảnh (vd: https://...)") },
            modifier = Modifier.fillMaxWidth(),
            colors = TextFieldDefaults.colors(
                focusedContainerColor = Color.White,
                unfocusedContainerColor = Color.White,
                focusedIndicatorColor = Color(0xFF3A7713),
                unfocusedIndicatorColor = Color(0xFF1E7214)
            )
        )

        Spacer(Modifier.height(10.dp))

        Button(
            onClick = {
                if (name.isNotEmpty() && category.isNotEmpty() && price.isNotEmpty() && imageUrl.isNotEmpty()) {
                    val product = hashMapOf(
                        "name" to name,
                        "category" to category,
                        "price" to price,
                        "imageUrl" to imageUrl
                    )

                    if (editingId == null) {
                        // Thêm sản phẩm mới
                        firestore.collection("products").add(product)
                        Toast.makeText(context, "Đã thêm sản phẩm!", Toast.LENGTH_SHORT).show()
                    } else {
                        // Cập nhật sản phẩm
                        firestore.collection("products").document(editingId!!)
                            .update(product as Map<String, Any>)
                        Toast.makeText(context, "Đã cập nhật sản phẩm!", Toast.LENGTH_SHORT).show()
                        editingId = null
                    }

                    name = ""
                    category = ""
                    price = ""
                    imageUrl = ""
                } else {
                    Toast.makeText(context, "Vui lòng nhập đủ thông tin!", Toast.LENGTH_SHORT)
                        .show()
                }
            },
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF276E13))
        ) {
            Text(if (editingId == null) "Thêm sản phẩm" else "Cập nhật", color = Color.White)
        }

        Spacer(Modifier.height(16.dp))

        // --- DANH SÁCH SẢN PHẨM ---
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            items(products) { product ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(8.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(4.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (product.imageUrl.isNotEmpty()) {
                            Image(
                                painter = rememberAsyncImagePainter(product.imageUrl),
                                contentDescription = product.name,
                                modifier = Modifier
                                    .size(70.dp)
                                    .border(1.dp, Color.Gray),
                                contentScale = ContentScale.Crop
                            )
                        }
                        Spacer(Modifier.width(10.dp))
                        Column(Modifier.weight(1f)) {
                            Text(product.name, fontWeight = FontWeight.Bold)
                            Text("Loại: ${product.category}", fontSize = 13.sp)
                            Text("Giá: ${product.price} VNĐ", fontSize = 13.sp)
                        }
                        IconButton(onClick = {
                            name = product.name
                            category = product.category
                            price = product.price
                            imageUrl = product.imageUrl
                            editingId = product.id
                        }) {
                            Icon(
                                Icons.Default.Edit,
                                contentDescription = "Sửa",
                                tint = Color(0xFF1E88E5)
                            )
                        }
                        IconButton(onClick = {
                            firestore.collection("products").document(product.id).delete()
                            Toast.makeText(context, "Đã xóa sản phẩm", Toast.LENGTH_SHORT).show()
                        }) {
                            Icon(Icons.Default.Delete, contentDescription = "Xóa", tint = Color.Red)
                        }
                    }
                }
            }
        }

// --- NÚT ĐĂNG XUẤT Ở DƯỚI CÙNG ---
        Spacer(Modifier.height(20.dp))
        Button(
            onClick = {
                FirebaseAuth.getInstance().signOut()
                navController.navigate(Screen.Signin.rout)
            },
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFA83F16)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Đăng xuất", color = Color.White)
        }

    }
}
