package com.example.com

import io.ktor.server.application.*

fun main(args: Array<String>) {
    io.ktor.server.netty.EngineMain.main(args)
}

fun Application.mainModule() {
    // println(readFile("src/main/resources/data/timetable_data.csv"))
    configureRouting()
}