
package com.example.com

import io.ktor.server.application.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import io.ktor.server.http.content.staticResources
import io.ktor.http.*
import io.ktor.server.pebble.*  

// haf: Converted one Event into JSON so can interact w frontend via js 
// lowkey just ignore this for now lol 
fun Event.toJson() = """{
    "day": "$day",
    "moduleCode": "$moduleCode",
    "module": "$module",
    "typeOfClass": "$typeOfClass",
    "startTime": "$startTime",
    "endTime": "$endTime",
    "location": "$location",
    "professor": "$professor",
    "seeAllStatus": $seeAllStatus,
    "chosenEvent": $chosenEvent
}"""

fun Application.configureRouting() {
    routing {
        staticResources("/", "static")

// haf: created events route
        get("/events") {
            val events = readFile("src/main/resources/data/timetable_data.csv")

            val json = events.joinToString(",", "[", "]") {
                it.toJson()
            }

            call.respondText(json, ContentType.Application.Json)
        }
        // haf: created timetable route
        
        // get("/") {

        //     val all = readFile("src/main/resources/data/timetable_data.csv") //reads csv data
        //     val mine = all.filter { it.chosenEvent == true } //only shows the 1st of a set of tutorials
        //     val byDay = mine.groupBy { it.day } // groups events by day
        //     val nextClass = byDay.values.firstOrNull()?.firstOrNull()

        //     call.respond(PebbleContent("timetable.peb", mapOf("byDay" to byDay, "nextClass" to (nextClass ?: ""))))
        // }

        get("/") {
            val all = readFile("src/main/resources/data/timetable_data.csv")
            val mine = all.filter { it.chosenEvent }
            val byDay = mine.byDay()                      // weekday order, sorted by time
            val nextClass = byDay.firstOrNull()?.events?.firstOrNull()

            val model = mutableMapOf<String, Any>("byDay" to byDay)
            if (nextClass != null) model["nextClass"] = nextClass

            call.respond(PebbleContent("timetable.peb", model))
        }

        // tutorial sel goes hereeee

        val all = readFile("src/main/resources/data/timetable_data.csv")
            val selectGroups = all
                                .filter { it.seeAllStatus == true }
                                .groupBy { it.moduleCode to it.typeOfClass}
                                .map { (key, events) -> 
                                    SelectGroup(
                                        id = events.first().groupId,
                                        module = events.first().module, 
                                        typeOfClass = key.second,
                                        days = events.byDay()
                                    )}


        get("/tutorial-select") {
            call.respond(PebbleContent("tutorial-select.peb", mapOf("groups" to selectGroups)))
        }

        get("/tutorial-select/{groupId}") {
            val group = selectGroups.find { it.id == call.parameters["groupId"] }
                ?: return@get call.respond(HttpStatusCode.NotFound)

            call.respond(PebbleContent("tutorial-select.peb", mapOf("group" to group)))
        }
        

    }
}
