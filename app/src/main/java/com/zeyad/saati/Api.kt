package com.zeyad.saati

import java.net.HttpURLConnection
import java.net.URL

/** نتيجة أي طلب: الكود والجسم، عشان نقدر نقول للمستخدم السبب الحقيقي. */
data class HttpResult(val code: Int, val body: String?, val error: String?)

object Api {

    private const val CONNECT_TIMEOUT = 20000
    private const val READ_TIMEOUT = 45000

    private fun open(url: String): HttpURLConnection {
        val c = URL(url).openConnection() as HttpURLConnection
        c.connectTimeout = CONNECT_TIMEOUT
        c.readTimeout = READ_TIMEOUT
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
     * POST على Apps Script:
     *  - بيبعت الجسم بطول ثابت (مش chunked) عشان السيرفر يقراه على طول.
     *  - بيرد بـ 302 على script.googleusercontent، فبنمشي وراه بإيدينا
     *    بطلب GET جديد، ونرجّع الكود والخطأ الحقيقي لو حصلت مشكلة.
     */
    fun post(url: String, body: String): HttpResult {
        var location = url
        var method = "POST"
        var payload: ByteArray? = body.toByteArray(Charsets.UTF_8)

        var hop = 0
        while (hop < 4) {
            hop++
            var c: HttpURLConnection? = null
            try {
                c = open(location)
                c.requestMethod = method
                c.instanceFollowRedirects = false
                if (payload != null) {
                    c.doOutput = true
                    c.setRequestProperty("Content-Type", "text/plain;charset=UTF-8")
                    c.setFixedLengthStreamingMode(payload.size)
                    c.outputStream.use { it.write(payload) }
                }
                val code = c.responseCode
                if (code in 300..399) {
                    val next = c.getHeaderField("Location")
                    c.disconnect()
                    c = null
                    if (next.isNullOrBlank()) {
                        return HttpResult(code, null, "redirect without a location")
                    }
                    location = if (next.startsWith("http")) next else resolve(url, next)
                    method = "GET"
                    payload = null
                    continue
                }
                if (code < 200 || code >= 300) {
                    return HttpResult(code, null, "HTTP " + code)
                }
                val text = c.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
                return HttpResult(code, text, null)
            } catch (e: Exception) {
                return HttpResult(0, null, e.javaClass.simpleName + ": " + (e.message ?: ""))
            } finally {
                try { c?.disconnect() } catch (e: Exception) { }
            }
        }
        return HttpResult(0, null, "too many redirects")
    }

    private fun resolve(base: String, next: String): String {
        return try {
            URL(URL(base), next).toString()
        } catch (e: Exception) {
            next
        }
    }
}
