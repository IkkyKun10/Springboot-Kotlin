package com.riezki.springboot.Springboot_Kotlin.repository

import com.riezki.springboot.Springboot_Kotlin.entity.Product
import org.springframework.data.jpa.repository.JpaRepository

interface ProductRepository : JpaRepository<Product, String>