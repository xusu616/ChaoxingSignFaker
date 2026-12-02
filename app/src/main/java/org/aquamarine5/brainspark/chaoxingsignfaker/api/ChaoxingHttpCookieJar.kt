package org.aquamarine5.brainspark.chaoxingsignfaker.api

import okhttp3.Cookie
import okhttp3.CookieJar
import okhttp3.HttpUrl

class ChaoxingHttpCookieJar : CookieJar {
    private val cookieStore = mutableMapOf<String, List<Cookie>>()
    private var chaoxingCookieSession = emptyList<Cookie>()

    private fun canonicalHost(host: String): String =
        if (host == ChaoxingSignRoute.HOST_DATA_XXT) ChaoxingSignRoute.HOST_ORIGIN else host

    private fun isChaoxingHost(host: String): Boolean =
        host == "chaoxing.com" || host.endsWith(".chaoxing.com")

    @Synchronized
    override fun saveFromResponse(url: HttpUrl, cookies: List<Cookie>) {
        if (isChaoxingHost(url.host) && url.encodedPath == "/fanyalogin") {
            chaoxingCookieSession = cookies.toList()
            cookieStore.clear()
            return
        }
        if (isChaoxingHost(url.host) && url.encodedPath == "/apis/login/userLogin4Uname.do") {
            chaoxingCookieSession = mergeCookies(chaoxingCookieSession, cookies)
            return
        }
        val host = canonicalHost(url.host)
        cookieStore[host] = mergeCookies(cookieStore[host].orEmpty(), cookies)
    }

    @Synchronized
    override fun loadForRequest(url: HttpUrl): List<Cookie> {
        val host = canonicalHost(url.host)
        val hostCookies = cookieStore[host].orEmpty()
        return if (isChaoxingHost(url.host) || host == ChaoxingSignRoute.HOST_ORIGIN) {
            mergeCookies(chaoxingCookieSession, hostCookies)
        } else {
            hostCookies
        }
    }

    private fun mergeCookies(previous: List<Cookie>, updates: List<Cookie>): List<Cookie> {
        val merged = linkedMapOf<String, Cookie>()
        for (cookie in previous) merged[cookie.name] = cookie
        for (cookie in updates) merged[cookie.name] = cookie
        return merged.values.toList()
    }
}
