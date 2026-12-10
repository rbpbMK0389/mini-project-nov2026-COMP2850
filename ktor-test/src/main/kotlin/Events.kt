package com.example.com

import java.io.File
import java.time.DayOfWeek
import java.time.LocalTime

// using PLACEHOLDER DATAA CHANGEEEEEE LATER
// needs some tests too

// ADD A TUTORIAL SELECTED BOOL IN CSV

data class Event (
    val day: DayOfWeek,
    val moduleCode: String,
    val module: String,
    val typeOfClass: String, //haf: to see whether its lec, labs or tutorials
    val startTime: LocalTime, //haf: added start and end time instead
    val endTime : LocalTime,
    val location: String,  // haf: added location
    val professor: String, // haf: added prof details
    val seeAllStatus: Boolean,
    var chosenEvent: Boolean
) {
    val groupId: String
        get() = "$moduleCode-${typeOfClass.trim().lowercase().replace(" ", "-")}-${module.trim().lowercase().replace(" ", "-")}"

    // NEW: filled in by the route, shown by the template. Empty = no clash
    var clashWarning: String = ""

    fun toggleChosenEventStatus(): Boolean {
        chosenEvent = !chosenEvent

        return chosenEvent
    }
}

// collect events by day
data class DayEvents(
    val day: DayOfWeek,
    val events: List<Event>
)

// collect events by type of class + module
data class SelectGroup(
    val id: String,
    val module: String,
    val typeOfClass: String,
    val days: List<DayEvents>
)

// group a list of events by day
fun List<Event>.byDay(): List<DayEvents> =
    groupBy { it.day }
        .map { (day, events) -> DayEvents(day, events.sortedBy { it.startTime }) }
        .sortedBy { it.day }

// haf : for clashes
fun clashes(a: Event, b: Event): Boolean =
    a.day == b.day && a.startTime < b.endTime && b.startTime < a.endTime

// haf: which of the student's chosen events would this slot clash with?
fun clashesFor(candidate: Event, all: List<Event>): List<Event> =
    all.filter { it.chosenEvent }                      
        .filter { it.groupId != candidate.groupId }    
        .filter { clashes(it, candidate) }             

fun readFile(filePath: String): List<Event> {
    val file = File(filePath)
    val eventList = mutableListOf<Event>()
    require(file.exists()) {"File does not exist"}

    // haf: added to skip the first line when needed to loop through csv file
    val lines = file.readLines()
    val dataLines = lines.drop(1)

    for (line in dataLines){
        val parts = line.split(",")

        // haf: updated values based on changes in data class
        val event = Event(
            DayOfWeek.valueOf(parts[0].uppercase().trim()),
            parts[1].trim(),
            parts[2].trim(),
            parts[3].trim(),
            LocalTime.parse(parts[4].trim()),
            LocalTime.parse(parts[5].trim()),
            parts[6].trim(),
            parts[7].trim(),
            parts[8].trim().toBoolean(),
            parts[9].trim().toBoolean()
        )
        eventList.add(event)
    }

    return eventList
}

    

// toggling between event being chosen


    



