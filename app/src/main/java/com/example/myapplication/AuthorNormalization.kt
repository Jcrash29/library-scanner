package com.example.myapplication

private const val UNKNOWN_AUTHOR = "Unknown author"

fun normalizeAuthor(author: String?): String {
    val normalized = author
        .orEmpty()
        .trim()
        .replace(Regex("\\s+"), " ")

    return if (normalized.isEmpty()) UNKNOWN_AUTHOR else normalized
}