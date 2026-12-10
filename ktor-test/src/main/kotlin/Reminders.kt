package com.example.com

import java.util.concurrent.ConcurrentHashMap

// the reminder choices the user can pick from
enum class ReminderOption(val minutes: Int) {
    FIFTEEN(15),
    TWENTY(20),
    THIRTY(30),
    FORTY_FIVE(45),
    SIXTY(60);

    companion object {
        // turns 30 into THIRTY, anything else (null, "abc", 99) into null
        fun fromMinutes(minutes: Int?): ReminderOption? = entries.find { it.minutes == minutes }
    }
}

// Events don't have an id, so build one from the group + day + start time
fun Event.reminderKey(): String = "$groupId@$day@$startTime"

// remembers which option each class has. In memory only, so it resets
// when the server restarts (same as chosenEvent in the Event list)
object ReminderStore {
    private val choices = ConcurrentHashMap<String, ReminderOption>()

    fun get(key: String): ReminderOption? = choices[key]

    // passing null clears the reminder for that class
    fun set(key: String, option: ReminderOption?) {
        if (option == null) choices.remove(key) else choices[key] = option
    }
}