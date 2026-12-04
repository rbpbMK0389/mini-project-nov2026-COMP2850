
package com.example.com

import io.ktor.server.application.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import io.ktor.server.http.content.staticResources
import io.ktor.http.*

// haf: Converted one Event into JSON so can interact w frontend via js 
fun Event.toJson() = """{
    "day": "$day",
    "moduleCode": "$moduleCode",
    "module": "$module",
    "typeOfClass": "$typeOfClass",
    "startTime": "$startTime",
    "endTime": "$endTime",
    "location": "$location",
    "professor": "$professor",
    "seeAllStatus": $seeAllStatus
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
    }
}
