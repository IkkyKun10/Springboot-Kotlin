package com.riezki.springboot.Springboot_Kotlin.service

import com.riezki.springboot.Springboot_Kotlin.model.CreateProductRequest
import com.riezki.springboot.Springboot_Kotlin.model.ListProductRequest
import com.riezki.springboot.Springboot_Kotlin.model.ProductResponse
import com.riezki.springboot.Springboot_Kotlin.model.UpdateProductRequest

interface ProductService {
    fun create(request: CreateProductRequest) : ProductResponse
    fun get(id: String) : ProductResponse
    fun update(id: String, request: UpdateProductRequest) : ProductResponse
    fun delete(id: String)
    fun getAll(req: ListProductRequest) : List<ProductResponse>
}