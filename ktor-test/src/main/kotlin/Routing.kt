package com.example.com

import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.http.content.*
import io.ktor.server.pebble.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import java.time.DayOfWeek
import java.time.LocalTime

private const val CSV_PATH = "src/main/resources/data/timetable_data.csv"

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

    val allEvents = readFile(CSV_PATH)

    val selectGroups = allEvents
        .filter { it.seeAllStatus }
        .groupBy { it.groupId }
        .map { (id, events) ->
            SelectGroup(
                id = id,
                module = events.first().module,
                typeOfClass = events.first().typeOfClass,
                days = events.byDay()
            )
        }

    routing {
        reminderRoutes(allEvents)
        staticResources("/", "static")

        // haf: created events route
        get("/events") {
            val events = readFile(CSV_PATH)

            val json = events.joinToString(",", "[", "]") {
                it.toJson()
            }

            call.respondText(json, ContentType.Application.Json)
        }

        get("/") {
            val byDay = allEvents.filter { it.chosenEvent }.byDay() // weekday order, sorted by time
            val nextClass = byDay.firstOrNull()?.events?.firstOrNull()

            val model = mutableMapOf<String, Any>("byDay" to byDay)
            if (nextClass != null) model["nextClass"] = nextClass

            call.respond(PebbleContent("timetable.peb", model))
        }

        get("/tutorial-select") {
            call.respond(PebbleContent("tutorial-select.peb", mapOf("groups" to selectGroups)))
        }

        // haf : works out a clash warning for every slot before showing the page
        get("/tutorial-select/{groupId}") {
            val group = selectGroups.find { it.id == call.parameters["groupId"] }
                ?: return@get call.respond(HttpStatusCode.NotFound)

            group.days.flatMap { it.events }.forEach { slot ->
                val clashing = clashesFor(slot, allEvents)   // allEvents, so your picks are kept
                slot.clashWarning = clashing.joinToString(", ") { "${it.module} ${it.typeOfClass}" }
            }

            call.respond(PebbleContent("tutorial-select.peb", mapOf("group" to group)))
        }

        // collects the data from the form
        post("/submit") {
            val params = call.receiveParameters()

            val groupId = params["groupId"]
            val day = params["day"]?.let { runCatching { DayOfWeek.valueOf(it.trim().uppercase()) }.getOrNull() }
            val startTime = params["startTime"]?.let { runCatching { LocalTime.parse(it.trim()) }.getOrNull() }
            val location = params["location"]?.trim()

            if (groupId == null || day == null || startTime == null || location == null) {
                return@post call.respond(HttpStatusCode.BadRequest, "Missing or invalid form data")
            }

            val group = selectGroups.find { it.id == groupId }
                ?: return@post call.respond(HttpStatusCode.NotFound, "Unknown group: $groupId")

            val groupEvents = group.days.flatMap { it.events }

            val target = groupEvents.find {
                it.day == day && it.startTime == startTime && it.location == location
            } ?: return@post call.respond(HttpStatusCode.NotFound, "No matching class in that group")
            
            // haf: block the swap if it clashes with a class they're already in
            val clashing = clashesFor(target, allEvents)
            if (clashing.isNotEmpty()) {
                return@post call.respond(
                    HttpStatusCode.Conflict,
                    "Can't select this slot: it clashes with " +
                        clashing.joinToString(", ") { "${it.module} ${it.typeOfClass}" }
                )
            }

            groupEvents.forEach { it.chosenEvent = (it === target) }

            call.respondRedirect("/")
        }
    }
}