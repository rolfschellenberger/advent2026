package com.rolf.util

import java.security.MessageDigest
import java.util.HexFormat

private val MD5 = MessageDigest.getInstance("MD5")

fun md5(input: String, uppercase: Boolean = true): String {
    MD5.update(input.toByteArray())
    val digest = MD5.digest()
    val hexFormat = if (uppercase) HexFormat.of().withUpperCase() else HexFormat.of()
    return hexFormat.formatHex(digest)
}
