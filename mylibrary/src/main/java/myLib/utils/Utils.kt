package com.library.utils

import java.io.File
import java.io.UnsupportedEncodingException
import java.security.MessageDigest
import java.security.NoSuchAlgorithmException
import kotlin.experimental.and

fun getUniqueId(url: String, dirPath: String, fileName: String): Int {

    val string = url + File.separator + dirPath + File.separator + fileName
    //File.separator = system separator (/ in Linux/Mac, \ in Windows)
    //https://example.com/video.mp4/downloads/video.mp4

    val hash: ByteArray = try {
        MessageDigest.getInstance("MD5").digest(string.toByteArray(charset("UTF-8")))
        //MD5 converts any input into fixed length bytes (16 bytes).
//        Input
//        https://example.com/video.mp4/downloads/video.mp4
//
//        MD5 Output (bytes):
//        [12, 44, -55, ...]
    } catch (e: NoSuchAlgorithmException) {
        throw RuntimeException("NoSuchAlgorithmException", e)
    } catch (e: UnsupportedEncodingException) {
        throw RuntimeException("UnsupportedEncodingException", e)
    }

    val hex = StringBuilder(hash.size * 2)
    //We will convert bytes to hexadecimal string.
    //
    //Example:
    //
    //Byte: 12 → Hex: 0c
    //Byte: 255 → Hex: ff

    for (b in hash) { // We process each byte of the MD5 hash.
        if (b and 0xFF.toByte() < 0x10) hex.append("0") // Convert Byte to Unsigned //If value is smaller than 16, hex becomes single digit.
        //Because Kotlin Byte is signed (-128 to 127)
        //But hex conversion needs 0–255.
        hex.append(Integer.toHexString((b and 0xFF.toByte()).toInt()))
        //Example conversion:
        //
        //Byte → Hex
        //12   → 0c
        //255  → ff
        //33   → 21
        //
        //Now hex becomes something like:
        //
        //0c8fa3b2c19d2f...
    }

    return hex.toString().hashCode()
    //Now we convert hex string to Java hashCode() integer.
    //
    //Example:
    //
    //"0c8fa3b2c19d2f" → 172938472
    //
    //This becomes the unique ID.

}