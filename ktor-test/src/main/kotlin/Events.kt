package com.example.com

import java.io.File
import java.time.DayOfWeek
import java.time.LocalTime

// using PLACEHOLDER DATAA CHANGEEEEEE LATER
// needs some tests too

data class Event (
    val day: DayOfWeek,
    val lectureCode: String,
    val module: String,
    val time: LocalTime,
    val seeAllStatus: Boolean
)

val eventList = mutableListOf<Event>()

fun readFile(filePath: String): List<Event> {
    val file = File(filePath)
    require(file.exists()) {"File does not exist"}

    file.forEachLine {
        val parts = it.split(",")
        val event = Event(
            DayOfWeek.valueOf(parts[0].uppercase().trim()),
            parts[1], 
            parts[2],
            LocalTime.parse(parts[3].trim()),
            parts[4].toBoolean()
            )
        eventList.add(event)
    }

    return eventList.removeAt(0)
}



