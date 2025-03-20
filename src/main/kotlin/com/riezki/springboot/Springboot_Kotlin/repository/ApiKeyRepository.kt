package com.riezki.springboot.Springboot_Kotlin.repository

import com.riezki.springboot.Springboot_Kotlin.entity.ApiKey
import org.springframework.data.jpa.repository.JpaRepository

interface ApiKeyRepository : JpaRepository<ApiKey, String>