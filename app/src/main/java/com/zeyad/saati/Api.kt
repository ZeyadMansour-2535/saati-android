package com.zeyad.saati

import java.net.HttpURLConnection
import java.net.URL

object Api {

    private fun open(url: String): HttpURLConnection {
        val c = URL(url).openConnection() as HttpURLConnection
        c.connectTimeout = 15000
        c.readTimeout = 25000
        c.setRequestProperty("Accept", "application/json")
        return c
    }

    private fun read(c: HttpURLConnection): String? {
        val code = c.responseCode
        if (code < 200 || code >= 300) return null
        return c.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
    }

    fun getRaw(url: String): String? {
        var c: HttpURLConnection? = null
        return try {
            c = open(url)
            c.requestMethod = "GET"
            c.instanceFollowRedirects = true
            read(c)
        } catch (e: Exception) {
            null
        } finally {
            try { c?.disconnect() } catch (e: Exception) { }
        }
    }

    fun getJson(base: String, query: String): String? {
        val sep = if (base.contains("?")) "&" else "?"
        return getRaw(base + sep + query)
    }

    /**
     * Apps Script بيرد على الـ POST بـ 302 على googleusercontent،
     * فلازم نقرا الـ Location ونعمل GET عليه — نفس اللي المتصفح بيعمله.
     */
    fun postJson(url: String, body: String): String? {
        var c: HttpURLConnection? = null
        return try {
            c = open(url)
            c.requestMethod = "POST"
            c.instanceFollowRedirects = false
            c.doOutput = true
            c.setRequestProperty("Content-Type", "text/plain;charset=UTF-8")
            c.outputStream.use { it.write(body.toByteArray(Charsets.UTF_8)) }
            val code = c.responseCode
            if (code in 300..399) {
                val loc = c.getHeaderField("Location")
                c.disconnect()
                c = null
                if (loc.isNullOrBlank()) null else getRaw(loc)
            } else {
                read(c)
            }
        } catch (e: Exception) {
            null
        } finally {
            try { c?.disconnect() } catch (e: Exception) { }
        }
    }
}
