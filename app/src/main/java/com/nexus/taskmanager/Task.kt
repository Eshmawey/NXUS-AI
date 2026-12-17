package com.nexus.taskmanager

data class Task(
    val id: Long,
    val title: String,
    var isCompleted: Boolean
)
