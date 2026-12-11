package com.rolf.day11

import com.rolf.Day

fun main() {
    Solve().run()
}

class Solve : Day() {
    override fun solve1(lines: List<String>, test: Boolean) {
        var acc = 2026L
        for (line in lines) {
            acc = execute(line, acc)
        }
        println(acc)
    }

    private fun execute(line: String, acc: Long): Long {
        if (!isAllowed(line, acc)) {
            return acc
        }

        val parts = line
            .replace("acc", acc.toString())
            .split(" ")
        val a = parts[2].toLong()
        val operator = parts[3]
        val b = parts[4].toLong()

        return when (operator) {
            "+" -> a + b
            "-" -> a - b
            else -> throw IllegalStateException("Wrong operator $operator")
        }
    }

    private fun isAllowed(line: String, acc: Long): Boolean {
        val ifStatement = line.split(" if ")
        if (ifStatement.size == 2) {
            val (_, operator, v) = ifStatement[1].split(" ")
            val value = v.toLong()
            return when (operator) {
                ">" -> acc > value
                "<" -> acc < value
                else -> false
            }
        }
        return true
    }

    override fun solve2(lines: List<String>, test: Boolean) {
        val program = lines.filter { it.isNotBlank() }.map { parse(it) }
        var set = listOf(2026L..2026L)
        for (ins in program.reversed()) {
            set = preimage(ins, set)
        }
        val count = set.sumOf { it.last - it.first + 1 }
        println(count)
    }

    private data class Instr(
        val negate: Boolean, // true: acc = c - acc, false: acc = acc + c
        val c: Long,
        val condLo: Long,
        val condHi: Long,
        val conditional: Boolean,
    )

    private val inf = 1_000_000_000_000_000_000L

    private fun parse(line: String): Instr {
        val p = line.split(" ")
        val negate: Boolean
        val c: Long
        if (p[2] == "acc") {
            negate = false
            c = if (p[3] == "+") p[4].toLong() else -p[4].toLong()
        } else {
            negate = true
            c = p[2].toLong()
        }
        var lo = -inf
        var hi = inf
        var conditional = false
        if (p.size > 5) {
            conditional = true
            val v = p[8].toLong()
            if (p[7] == ">") lo = v + 1 else hi = v - 1
        }
        return Instr(negate, c, lo, hi, conditional)
    }

    private fun merge(ranges: List<LongRange>): List<LongRange> {
        val sorted = ranges.filter { !it.isEmpty() }.sortedBy { it.first }
        val out = mutableListOf<LongRange>()
        for (r in sorted) {
            val last = out.lastOrNull()
            if (last != null && r.first <= last.last + 1) {
                out[out.size - 1] = last.first..maxOf(last.last, r.last)
            } else {
                out.add(r)
            }
        }
        return out
    }

    // Set of x such that instr(x) is in s.
    private fun preimage(ins: Instr, s: List<LongRange>): List<LongRange> {
        val result = mutableListOf<LongRange>()
        for (r in s) {
            // cond false: x unchanged
            if (ins.conditional) {
                if (ins.condLo > -inf) result.add(r.first..minOf(r.last, ins.condLo - 1))
                if (ins.condHi < inf) result.add(maxOf(r.first, ins.condHi + 1)..r.last)
            }
            // cond true: x in cond range and g(x) in r
            val g = if (ins.negate) (ins.c - r.last)..(ins.c - r.first) else (r.first - ins.c)..(r.last - ins.c)
            result.add(maxOf(g.first, ins.condLo)..minOf(g.last, ins.condHi))
        }
        return merge(result)
    }
}
