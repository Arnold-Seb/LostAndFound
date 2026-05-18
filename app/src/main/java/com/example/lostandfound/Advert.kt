package com.example.lostandfound

data class Advert(
    val id: Int,
    val postType: String,
    val name: String,
    val phone: String,
    val description: String,
    val dateLostFound: String,
    val location: String,
    val category: String,
    val imageUri: String,
    val createdAt: String,
    val latitude: Double,
    val longitude: Double
)