package com.riezki.springboot.Springboot_Kotlin.service.impl

import com.riezki.springboot.Springboot_Kotlin.entity.Product
import com.riezki.springboot.Springboot_Kotlin.error.NotFoundException
import com.riezki.springboot.Springboot_Kotlin.model.CreateProductRequest
import com.riezki.springboot.Springboot_Kotlin.model.ListProductRequest
import com.riezki.springboot.Springboot_Kotlin.model.ProductResponse
import com.riezki.springboot.Springboot_Kotlin.model.UpdateProductRequest
import com.riezki.springboot.Springboot_Kotlin.repository.ProductRepository
import com.riezki.springboot.Springboot_Kotlin.service.ProductService
import com.riezki.springboot.Springboot_Kotlin.validate.ValidationUtil
import org.springframework.data.domain.PageRequest
import org.springframework.data.repository.findByIdOrNull
import org.springframework.stereotype.Service
import java.util.Date
import java.util.stream.Collectors

@Service
class ProductServiceImpl(
    private val repository: ProductRepository,
    private val validationUtil: ValidationUtil
) : ProductService {
    override fun create(request: CreateProductRequest): ProductResponse {
        validationUtil.validate(request)

        val product = Product(
            id = request.id!!,
            name = request.name!!,
            price = request.price!!,
            quantity = request.quantity!!,
            createdAt = Date(),
            updatedAt = null
        )

        repository.save(product)

        return convertToProductResponse(product)
    }

    override fun get(id: String): ProductResponse {
        val product = findProductByIdOrThrowNotFound(id)
        return convertToProductResponse(product)
    }

    override fun update(id: String, request: UpdateProductRequest): ProductResponse {
        val product = findProductByIdOrThrowNotFound(id)

        validationUtil.validate(request)

        product.apply {
            name = request.name!!
            price = request.price!!
            quantity = request.quantity!!
            updatedAt = Date()
        }

        repository.save(product)
        return convertToProductResponse(product)
    }

    override fun delete(id: String) {
        val product = findProductByIdOrThrowNotFound(id)
        repository.delete(product)
    }

    override fun getAll(req: ListProductRequest): List<ProductResponse> {
        val page = repository.findAll(PageRequest.of(req.page, req.size))
        val products = page.get().collect(Collectors.toList())
        return products.map { convertToProductResponse(it) }
    }

    private fun findProductByIdOrThrowNotFound(id: String): Product {
        return repository.findByIdOrNull(id) ?: throw NotFoundException()
    }

    private fun convertToProductResponse(product: Product): ProductResponse {
        return ProductResponse(
            id = product.id,
            name = product.name,
            price = product.price,
            quantity = product.quantity,
            createdAt = product.createdAt,
            updatedAt = product.updatedAt,
        )
    }
}