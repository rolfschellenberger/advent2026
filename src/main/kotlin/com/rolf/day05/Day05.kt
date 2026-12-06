package com.rolf.day05

import com.rolf.Day

fun main() {
    Solve().run()
}

class Solve : Day() {
    override fun solve1(lines: List<String>, test: Boolean) {
        val buttons = lines[0].split(' ')

        val values = mutableSetOf(0)
        repeat(3) {
            val newValues = mutableSetOf<Int>()
            for (button in buttons) {
                for (value in values) {
                    val newValue = runInstruction(button, value)
                    newValues.add(newValue)
                }
            }
            values.addAll(newValues)
        }
        println(values.sum())
    }

    private fun runInstruction(instruction: String, value: Int): Int {
        val input = instruction.replace("[", "").replace("]", "")
        val result = when {
            input.startsWith("*") -> {
                val a = input.replace("*", "").toInt()
                value * a
            }

            input.startsWith("/") -> {
                val a = input.replace("/", "").toInt()
                value / a
            }

            input.contains("->") -> {
                val (a, b) = input.split("->")
                value.toString().replace(a, b).toInt()
            }

            input == "oct" -> {
                value.toString(8).toInt()
            }

            input == "bksp" -> {
                val str = value.toString()
                if (str.length == 1) return 0
                str.substring(0, str.length - 1).toInt()
            }

            else -> {
                if (value == 0) return input.toInt()
                "$value$input".toInt()
            }
        }

        // Can only display at most 4 digits
        if (result.toString().length > 4) {
            return value
        }
        return result
    }

    override fun solve2(lines: List<String>, test: Boolean) {
        val buttons = lines[0].split(' ')

        // The idea this time is to keep pressing buttons until we found all outputs (with a max length of 4)
        // This means that we can keep pressing any button until no new number is found
        val values = mutableSetOf(0)
        while (true) {
            val newValues = mutableSetOf<Int>()
            for (button in buttons) {
                for (value in values) {
                    val newValue = runInstruction(button, value)
                    newValues.add(newValue)
                }
            }
            newValues.removeAll(values)
            if (newValues.isEmpty()) break
            values.addAll(newValues)
        }
        println(values.sum())
    }
}
