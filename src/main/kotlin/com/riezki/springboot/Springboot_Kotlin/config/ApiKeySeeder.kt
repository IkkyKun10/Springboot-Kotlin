package com.riezki.springboot.Springboot_Kotlin.config

import com.riezki.springboot.Springboot_Kotlin.entity.ApiKey
import com.riezki.springboot.Springboot_Kotlin.repository.ApiKeyRepository
import org.springframework.boot.ApplicationArguments
import org.springframework.boot.ApplicationRunner
import org.springframework.stereotype.Component

@Component
class ApiKeySeeder(
    private val apiKeyRepository: ApiKeyRepository
): ApplicationRunner {

    val apiKey = "SECRET"

    override fun run(args: ApplicationArguments?) {
        if (!apiKeyRepository.existsById(apiKey)) {
            val entity = ApiKey(id = apiKey)
            apiKeyRepository.save(entity)
        }
    }
}