package com.founda.attendance.data.model

/**
 * Common interface for Students and Volunteers to be used in Excel exports.
 */
interface Reportable {
    val id: Long
    val name: String
    val date: String
    val isPresent: Boolean
    val progressRating: Int
}
