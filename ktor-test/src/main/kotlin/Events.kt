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
    val chosenEvent: Boolean
)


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

    
    



