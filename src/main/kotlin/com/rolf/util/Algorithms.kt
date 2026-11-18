package com.rolf.util

import java.security.MessageDigest
import java.util.HexFormat

fun md5(input: String, uppercase: Boolean = true): String {
    val digest = MessageDigest.getInstance("MD5").digest(input.toByteArray())
    val hexFormat = if (uppercase) HexFormat.of().withUpperCase() else HexFormat.of()
    return hexFormat.formatHex(digest)
}
