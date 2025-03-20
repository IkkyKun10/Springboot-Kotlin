package com.riezki.springboot.Springboot_Kotlin.model

data class WebResponse<T>(
    val code: Int,
    val status: String,
    val data: T
)
