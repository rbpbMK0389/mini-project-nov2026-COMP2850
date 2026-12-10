package com.example.com

import io.ktor.client.request.get
import io.ktor.client.statement.bodyAsText
import io.ktor.http.HttpStatusCode
import io.ktor.server.testing.testApplication
import java.io.File
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

private const val CSV_PATH = "src/main/resources/data/timetable_data.csv"

class TimetableTest {

    // CSV TESTS - read file directly so doesnt involve the server

    // checks every csv file has exactly 10 values
    @Test
    fun `every csv row has 10 columns`() {
        val rows = File(CSV_PATH).readLines().drop(1).filter { it.isNotBlank() }

        rows.forEach { assertEquals(10, it.split(",").size, "Bad row: $it") }
    }

    // checks the see-all-status and chosen-event columns only contain true/false so works w boolean
    @Test
    fun `last two csv columns are only true or false`() {
        val rows = File(CSV_PATH).readLines().drop(1).filter { it.isNotBlank() }

        rows.forEach {
            val cells = it.split(",").map { c -> c.trim() }
            assertTrue(cells[8] in listOf("true", "false"), "Bad value in: $it")
            assertTrue(cells[9] in listOf("true", "false"), "Bad value in: $it")
        }
    }

    // checks thst the readFile() can read the csv w/o crashing and gives back real data
    @Test
    fun `csv loads into events`() {
        val events = readFile(CSV_PATH)

        assertTrue(events.isNotEmpty())
        assertEquals("Software Engineering", events.first().module)
    }


    // PAGE TESTS - starts our app in memory and sends fake requests to it

    // checks that the home page works and contains real data
    @Test
    fun `home page loads and shows the timetable`() = testApplication {
        configure()

        val response = client.get("/")
        val body = response.bodyAsText()

        assertEquals(HttpStatusCode.OK, response.status) // 200 = page loaded fine
        assertContains(body, "Your Timetable") // template's heading is there
        assertContains(body, "Software Engineering") // data from csv is on page
        assertFalse("{{" in body, "Template placeholder was not filled in") // no left over or unfilled {{}}
    }


    // checks home page only shows events marked as chosen-event = true so it only shows the chosen tutorials not all options
    @Test
    fun `home page does not show events that were not chosen`() = testApplication {
        configure()

        val body = client.get("/").bodyAsText()

        // 17:00 Maths tutorial in Bragg 2.12 is in the csv but chosen-event is false
        assertFalse("Bragg 2.12" in body)
    }

    // checks the tutorial select page for Maths lists all of the time options there
    @Test
    fun `tutorial select page shows all the options`() = testApplication {
        configure()

        val response = client.get("/tutorial-select/2870-tutorial-maths")
        val body = response.bodyAsText()

        assertEquals(HttpStatusCode.OK, response.status)
        assertContains(body, "10:00 to 11:00")
        assertContains(body, "17:00 to 18:00")
    }


    // checks that if a tutorial group doesnt exsist it gives an error
    @Test
    fun `unknown tutorial group gives 404`() = testApplication {
        configure()

        assertEquals(HttpStatusCode.NotFound, client.get("/tutorial-select/nope").status)
    }


    // checks that events returns a JSON with the expected field names
    @Test
    fun `events endpoint returns json`() = testApplication {
        configure()

        val body = client.get("/events").bodyAsText().trim()

        assertTrue(body.startsWith("[") && body.endsWith("]"))
        assertContains(body, "\"moduleCode\"")
    }
}
