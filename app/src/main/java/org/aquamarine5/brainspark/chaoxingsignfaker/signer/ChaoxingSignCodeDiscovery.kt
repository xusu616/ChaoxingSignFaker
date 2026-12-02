package org.aquamarine5.brainspark.chaoxingsignfaker.signer

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.Request
import org.aquamarine5.brainspark.chaoxingsignfaker.api.ChaoxingHttpRequester
import org.aquamarine5.brainspark.chaoxingsignfaker.api.toOriginSignHost
import org.aquamarine5.brainspark.chaoxingsignfaker.utilities.checkPredictable
import org.aquamarine5.brainspark.chaoxingsignfaker.utilities.checkResponseThrowException
import org.aquamarine5.brainspark.chaoxingsignfaker.utilities.requirePredictable

object ChaoxingSignCodeDiscovery {
    private val input = Regex("<input\\b[^>]*>", RegexOption.IGNORE_CASE)
    private val nonElements = Regex("<!--[\\s\\S]*?-->|<(script|style)\\b[^>]*>[\\s\\S]*?</\\1\\s*>", RegexOption.IGNORE_CASE)
    private val attribute = Regex("([a-zA-Z][a-zA-Z0-9_-]*)\\s*=\\s*(['\"])(.*?)\\2", RegexOption.DOT_MATCHES_ALL)

    suspend fun fetch(
        requester: ChaoxingHttpRequester,
        activeId: Long,
        isGesture: Boolean,
        numberCount: Int? = null,
    ): String = withContext(Dispatchers.IO) {
        requirePredictable(activeId > 0) { "签到活动无效" }
        if (!isGesture) requirePredictable(numberCount != null && numberCount in 4..8) { "当前签到码长度未适配" }
        currentCoroutineContext().ensureActive()
        val url = "https://mobilelearn.chaoxing.com/newsign/gesture".toHttpUrl().newBuilder()
            .addQueryParameter("activeId", activeId.toString())
            .addQueryParameter("type", "0")
            .build()
        val html = requester.newCall(Request.Builder().get().url(url).build()).execute().use { response ->
            response.checkResponseThrowException()
            val finalUrl = response.request.url.toOriginSignHost()
            checkPredictable(response.code == 200 && finalUrl.scheme == "https" && finalUrl.port == 443 &&
                finalUrl.username.isEmpty() && finalUrl.password.isEmpty() && finalUrl.host == url.host && finalUrl.encodedPath == url.encodedPath) {
                "取码页面发生跳转，请重新进入活动或手动输入"
            }
            response.body.string()
        }
        currentCoroutineContext().ensureActive()
        val values = input.findAll(nonElements.replace(html, "")).mapNotNull { tag ->
            val attributes = attribute.findAll(tag.value).associate { it.groupValues[1].lowercase() to it.groupValues[3] }
            if (attributes["id"] == "code") attributes["value"] else null
        }.toList()
        val code = values.singleOrNull()
        checkPredictable(code != null) { "当前页面未提供唯一的签到码，请手动输入" }
        val isValid = if (isGesture) {
            Regex("^[1-9]{4,9}$").matches(code) && code.toSet().size == code.length
        } else {
            Regex("^[0-9]{4,8}$").matches(code) && code.length == numberCount
        }
        checkPredictable(isValid) { "当前页面返回的签到码格式不匹配，请手动输入" }
        code
    }
}
