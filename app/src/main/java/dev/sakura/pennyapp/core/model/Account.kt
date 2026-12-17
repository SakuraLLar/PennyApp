package dev.sakura.pennyapp.core.model

data class Account(
    val id: Long =0,
    val name: String,
    val currencyCode: String,
    val isActive: Boolean = true,
)
