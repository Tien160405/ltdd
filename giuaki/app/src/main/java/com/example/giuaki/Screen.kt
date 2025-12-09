package com.example.giuaki

sealed class Screen(val rout: String){
    object Home : Screen("home")
    object Signin : Screen("signin")
    object Signup : Screen("signup")
    object ProductData : Screen("productData")

}
