package com.riezki.springboot.Springboot_Kotlin.controller

import com.riezki.springboot.Springboot_Kotlin.model.*
import com.riezki.springboot.Springboot_Kotlin.service.ProductService
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController

@RestController
class ProductController(
    private val productService: ProductService
) {

    @PostMapping(
        value = ["/api/v1/product"],
        produces = ["application/json"],
        consumes = ["application/json"]
    )
    fun createProduct(@RequestBody request: CreateProductRequest) : WebResponse<ProductResponse> {
        val response = productService.create(request)

        return WebResponse(
            code = 200,
            status = "Success",
            data = response
        )
    }

    @GetMapping(
        value = ["/api/v1/products/{id}"],
        produces = ["application/json"]
    )
    fun getProduct(@PathVariable(value = "id") id: String) : WebResponse<ProductResponse> {
        val response = productService.get(id)
        return WebResponse(
            code = 200,
            status = "Success",
            data = response
        )
    }

    @PutMapping(
        value = ["/api/v1/products/{id}"],
        produces = ["application/json"],
        consumes = ["application/json"]
    )
    fun updateProduct(
        @PathVariable(value = "id") id: String,
        @RequestBody request: UpdateProductRequest
    ) : WebResponse<ProductResponse> {
        val response = productService.update(id, request)
        return WebResponse(
            code = 200,
            status = "Success",
            data = response
        )
    }

    @DeleteMapping(
        value = ["/api/v1/products/{id}"],
        produces = ["application/json"]
    )
    fun deleteProduct(@PathVariable(value = "id") id: String) : WebResponse<String> {
        productService.delete(id)
        return WebResponse(
            code = 200,
            status = "Success",
            data = "Product Deleted with ID $id"
        )
    }

    @GetMapping(
        value = ["/api/v1/products"],
        produces = ["application/json"]
    )
    fun getListOfProduct(
        @RequestParam(value = "page", defaultValue = "0") page: Int,
        @RequestParam(value = "size", defaultValue = "10") size: Int
    ) : WebResponse<List<ProductResponse>> {
        val response = productService.getAll(ListProductRequest(page, size))
        return WebResponse(
            code = 200,
            status = "Success",
            data = response
        )
    }
}