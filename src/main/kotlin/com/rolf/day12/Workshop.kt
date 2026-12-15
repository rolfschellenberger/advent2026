package com.rolf.day12

class Workshop(private val rooms: Map<String, Room>) {

    fun fewestSteps(expansions: Int): Long {
        val summaries = summariseRoomsExpandedTimes(expansions)
        return RoomGraph(rooms.getValue(START_ROOM).template, summaries).fewestStepsLeftToRight()
    }

    private fun summariseRoomsExpandedTimes(expansions: Int): Map<String, DoorDistances> {
        var summaries = rooms.mapValues { (_, room) -> DoorDistances.ofMundaneRoom(room) }
        repeat(expansions) {
            summaries = expandOnce(summaries)
        }
        return summaries
    }

    private fun expandOnce(children: Map<String, DoorDistances>): Map<String, DoorDistances> =
        rooms.mapValues { (_, room) -> RoomGraph(room.template, children).summarise() }

    companion object {
        const val START_ROOM = "T"
    }
}
