package org.aquamarine5.brainspark.chaoxingsignfaker.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import org.aquamarine5.brainspark.chaoxingsignfaker.entity.ChaoxingQRCodeParseResult
import org.aquamarine5.brainspark.chaoxingsignfaker.signer.ChaoxingManualQrInput

@Composable
fun ManualQrEncDialog(
    activeId: Long,
    accountName: String,
    isSubmissionEnabled: Boolean,
    onDismiss: () -> Unit,
    onSubmit: (ChaoxingQRCodeParseResult) -> Unit
) {
    var input by remember(activeId) { mutableStateOf("") }
    var errorText by remember(activeId) { mutableStateOf<String?>(null) }
    SnackbarAlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("手动提交 enc · 实验") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("当前账号：$accountName\n活动 ID：$activeId")
                Text("粘贴 enc、二维码链接或 SIGNIN 内容，仅为当前账号提交一次。输入只保留在本次对话框中。")
                Text("此入口不进行客户端 signCode 换码检查，由服务器判断旧 enc 是否有效。仍使用当前账号的会话、人脸、位置与验证码流程。环境异常不能直接说明 enc 已过期。")
                OutlinedTextField(
                    value = input,
                    onValueChange = {
                        input = it
                        errorText = null
                    },
                    label = { Text("enc 或完整二维码内容") },
                    isError = errorText != null,
                    supportingText = { errorText?.let { Text(it) } },
                    minLines = 2,
                    maxLines = 4,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                enabled = isSubmissionEnabled && input.isNotBlank(),
                onClick = {
                    runCatching { ChaoxingManualQrInput.parse(input, activeId) }
                        .onSuccess(onSubmit)
                        .onFailure { errorText = it.message ?: "二维码内容无法解析" }
                }
            ) { Text("提交本人签到") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("取消") } }
    )
}
