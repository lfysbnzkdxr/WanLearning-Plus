package com.wanlearning.plus.core.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * 玩 Android API 统一响应封装
 */
@Serializable
data class ApiResponse<T>(
    val data: T? = null,
    @SerialName("errorCode")
    val errorCode: Int = 0,
    @SerialName("errorMsg")
    val errorMsg: String = ""
)

/**
 * 扩展函数：判断响应是否成功
 */
val <T> ApiResponse<T>.isSuccess: Boolean
    get() = errorCode == 0

/**
 * 扩展函数：成功时执行操作
 */
inline fun <T> ApiResponse<T>.onSuccess(action: (T) -> Unit): ApiResponse<T> {
    if (isSuccess && data != null) {
        action(data)
    }
    return this
}

/**
 * 扩展函数：失败时执行操作
 */
inline fun <T> ApiResponse<T>.onError(action: (String) -> Unit): ApiResponse<T> {
    if (!isSuccess) {
        action(errorMsg)
    }
    return this
}
