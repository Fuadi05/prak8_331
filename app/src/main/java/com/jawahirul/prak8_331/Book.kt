package com.jawahirul.prak8_331

data class Book(
    var id: String? = null,
    val title: String? = null,
    val description: String? = null,
    val releaseDate: String? = null,
    var completed: Boolean = false
)
