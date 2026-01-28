package com.example.home4u

import java.time.LocalDate
import kotlin.jvm.JvmName

data class ActivityItem(
    var id: String = "",
    var title: String = "",
    var dateTimestamp: Long = 0L
) {
    constructor() : this("", "", 0L)
    @JvmName("localDate")
    fun getLocalDate(): LocalDate {
        return java.time.Instant.ofEpochMilli(dateTimestamp).atZone(java.time.ZoneId.systemDefault()).toLocalDate()
    }
}