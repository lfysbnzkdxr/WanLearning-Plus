package com.wanlearning.plus.core.common.ext

import android.content.Context
import android.widget.Toast

/**
 * Context 扩展函数
 */

fun Context.showToast(message: String) {
    Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
}

fun Context.showLongToast(message: String) {
    Toast.makeText(this, message, Toast.LENGTH_LONG).show()
}
