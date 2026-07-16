package com.wanlearning.plus.core.common.ext

/**
 * 字符串扩展函数
 */

/**
 * 判断字符串是否为 null 或空白
 */
fun String?.isBlankOrNull(): Boolean = this == null || this.trim().isEmpty()

/**
 * 如果字符串为 null 或空白，返回默认值
 */
fun String?.ifBlankOrNull(default: String): String {
    return if (isBlankOrNull()) default else this!!
}
