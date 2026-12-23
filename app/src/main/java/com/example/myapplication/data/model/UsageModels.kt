package com.example.myapplication.data.model

data class SubjectUsage(
    val subjectName: String,
    val count: Int
)

data class AuthorUsage(
    val authorName: String,
    val count: Int
)

data class GroupedSubject(
    val subjects: String,
    val count: Int
)
