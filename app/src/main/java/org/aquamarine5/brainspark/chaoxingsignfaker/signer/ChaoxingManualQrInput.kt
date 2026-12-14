package org.aquamarine5.brainspark.chaoxingsignfaker.signer

import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import org.aquamarine5.brainspark.chaoxingsignfaker.entity.ChaoxingQRCodeParseResult
import org.aquamarine5.brainspark.chaoxingsignfaker.utilities.requirePredictable

object ChaoxingManualQrInput {
    fun parse(input: String, activeId: Long): ChaoxingQRCodeParseResult {
        val value = input.trim()
        requirePredictable(value.isNotEmpty() && value.length <= 8192) {
            "请输入 enc 或完整的学习通二维码内容"
        }
        val result = if (value.matches(Regex("[0-9a-fA-F]{32}"))) {
            ChaoxingQRCodeParseResult(activeId, null, value)
        } else {
            if (value.startsWith("SIGNIN:")) {
                val ids = value.removePrefix("SIGNIN:").substringBefore("-").split("&")
                    .filter { it.substringBefore("=").trim().lowercase() in setOf("id", "aid") }
                    .map { it.substringAfter("=", "").trim() }
                requirePredictable(ids.isNotEmpty() && ids.all { it.toLongOrNull() == activeId }) {
                    "二维码活动 ID 与当前页面不一致"
                }
            } else {
                val url = value.toHttpUrlOrNull()
                requirePredictable(url != null && url.scheme in setOf("https", "http") &&
                    (url.host == "chaoxing.com" || url.host.endsWith(".chaoxing.com"))) {
                    "请输入 32 位十六进制 enc 或完整的学习通二维码内容"
                }
                requirePredictable(listOf("id", "aid", "c", "enc").all {
                    url.queryParameterValues(it).size <= 1
                }) { "二维码包含重复参数" }
                val ids = listOfNotNull(url.queryParameter("id"), url.queryParameter("aid"))
                requirePredictable(ids.isNotEmpty() && ids.all { it.toLongOrNull() == activeId }) {
                    "二维码活动 ID 与当前页面不一致"
                }
            }
            ChaoxingQRCodeSigner.parseQRCode(value)
        }
        requirePredictable(result.aid == activeId) { "二维码活动 ID 与当前页面不一致" }
        return result.copy(code = null)
    }
}
