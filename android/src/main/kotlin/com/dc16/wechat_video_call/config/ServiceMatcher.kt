package com.dc16.wechat_video_call.config

/**
 * Matches an enabled-accessibility-services setting string against this plugin.
 *
 * Android stores entries as `package/class` (fully qualified) or
 * `package/.RelativeClass`. OEMs sometimes add spaces around the colon separator.
 */
object ServiceMatcher {
    fun isEnabled(enabledServices: String?, packageName: String, className: String): Boolean {
        if (enabledServices.isNullOrBlank() || packageName.isBlank() || className.isBlank()) {
            return false
        }
        val full = "$packageName/$className"
        val relative = if (className.startsWith("$packageName.")) {
            "$packageName/${className.removePrefix(packageName)}"
        } else {
            null
        }
        return enabledServices.split(':').any { raw ->
            val entry = raw.trim()
            entry.equals(full, ignoreCase = true) ||
                (relative != null && entry.equals(relative, ignoreCase = true)) ||
                entry.endsWith("/$className", ignoreCase = true)
        }
    }
}
