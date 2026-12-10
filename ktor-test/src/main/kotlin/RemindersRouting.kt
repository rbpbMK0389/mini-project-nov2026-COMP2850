package com.example.com

import io.ktor.server.application.*
import io.ktor.server.pebble.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*

// one line of the reminders page (the template can't call extension functions,
// so everything it needs is pre-built here)
data class ReminderRow(
    val key: String,
    val moduleCode: String,
    val module: String,
    val typeOfClass: String,
    val day: String,
    val startTime: String,
    val location: String,
    val selectedMinutes: Int?
)

private const val FIELD_PREFIX = "reminder_"

// call this from inside routing { } in Routing.kt, passing the same allEvents list
fun Route.reminderRoutes(allEvents: List<Event>) {

    get("/reminders") {
        val rows = allEvents
            .filter { it.chosenEvent }                       // only the classes you're actually in
            .sortedWith(compareBy<Event>({ it.day }, { it.startTime }))
            .map { e ->
                ReminderRow(
                    key = e.reminderKey(),
                    moduleCode = e.moduleCode,
                    module = e.module,
                    typeOfClass = e.typeOfClass,
                    day = e.day.toString(),
                    startTime = e.startTime.toString(),
                    location = e.location,
                    selectedMinutes = ReminderStore.get(e.reminderKey())?.minutes
                )
            }

        val model = mapOf(
            "rows" to rows,
            "options" to ReminderOption.entries.map { it.minutes }
        )
        call.respond(PebbleContent("reminders.peb", model))
    }

    // the form sends one field per class: reminder_<key> = 15 / 20 / ... / "" (none)
    post("/reminders") {
        val params = call.receiveParameters()
        val validKeys = allEvents.map { it.reminderKey() }.toSet()

        params.entries().forEach { (name, values) ->
            if (!name.startsWith(FIELD_PREFIX)) return@forEach
            val key = name.removePrefix(FIELD_PREFIX)
            if (key !in validKeys) return@forEach

            val option = ReminderOption.fromMinutes(values.firstOrNull()?.toIntOrNull())
            ReminderStore.set(key, option)
        }

        call.respondRedirect("/reminders")
    }
}