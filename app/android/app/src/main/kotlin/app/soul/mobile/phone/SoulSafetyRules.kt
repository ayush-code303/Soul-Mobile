package app.soul.mobile.phone

/**
 * Native safety rules enforced before executing any on-screen automation action.
 * Prompt injection on a web page or message cannot bypass these checks because they
 * live in Kotlin rather than only in system prompts.
 */
object SoulSafetyRules {
    const val OWN_PACKAGE = "app.soul.mobile"
    const val SECRET_MASK = "••••"

    private val confirmWords = listOf(
        "send", "publish", "submit", "post", "pay", "payment", "purchase", "buy",
        "checkout", "transfer", "place order", "delete", "uninstall", "clear all",
        "logout", "log out", "sign out", "signout", "unregister", "authorize", "dial", "call",
        "发送", "发布", "提交", "支付", "付款", "购买", "下单", "转账", "删除", "清空", "卸载", "注销", "退出登录", "授权", "拨打",
    )

    private val confirmIdWords = setOf(
        "send", "publish", "submit", "pay", "payment", "checkout", "purchase", "buy",
        "transfer", "delete", "uninstall", "logout", "signout", "unregister", "authorize", "dial",
    )

    private val secretWords = listOf(
        "password", "passwd", "passcode", "verification code", "one-time", "otp",
        "cvv", "cvc", "pin code", "security code",
        "密码", "支付密码", "验证码", "校验码", "动态码", "安全码",
    )

    private val secretIdWords = setOf(
        "password", "passwd", "pwd", "passcode", "otp", "cvv", "cvc", "smscode", "verifycode", "authcode",
    )

    private val nonActionLabels = setOf(
        "payment history", "order history", "purchase history", "buy history",
        "payment method", "payment settings", "delete search history",
        "发送验证码", "获取验证码", "购买记录", "订单记录", "搜索历史",
    )

    val systemPackages = setOf(
        "com.android.settings",
        "com.android.systemui",
        "com.android.permissioncontroller",
        "com.google.android.permissioncontroller",
        "com.android.packageinstaller",
        "com.google.android.packageinstaller",
        "com.miui.securitycenter",
        "com.coloros.safecenter",
        "com.oplus.safecenter",
        "com.vivo.permissionmanager",
        "com.huawei.systemmanager",
        "com.hihonor.systemmanager",
        "com.samsung.android.lool",
        "com.android.keychain",
        "com.android.vpndialogs",
        "com.android.certinstaller",
    )

    val defaultDenyPackages = setOf(
        "com.paypal.android.p2pmobile",
        "com.google.android.apps.walletnfcrel",
        "com.google.android.apps.nbu.paisa.user",
        "net.one97.paytm",
        "com.phonepe.app",
        "com.eg.android.AlipayGphone",
        "com.unionpay",
    )

    val defaultConfirmEveryWritePackages = setOf(
        "com.whatsapp",
        "org.telegram.messenger",
        "com.instagram.android",
        "com.google.android.gm",
        "com.tencent.mm",
    )

    private val wordRegexCache = confirmWords.associateWith { word ->
        Regex(
            "(?<![\\p{L}\\p{N}_])" + word.split(' ').joinToString("\\s+") { Regex.escape(it) } +
                "(?![\\p{L}\\p{N}_])",
            RegexOption.IGNORE_CASE,
        )
    }

    fun isSystemPackage(pkg: String?): Boolean = pkg != null && pkg in systemPackages

    fun isDeniedPackage(pkg: String?, extraDeny: Set<String> = emptySet()): Boolean =
        pkg != null && (pkg in defaultDenyPackages || pkg in extraDeny)

    fun requiresEveryWriteConfirm(pkg: String?): Boolean =
        pkg != null && pkg in defaultConfirmEveryWritePackages

    fun sensitiveWord(label: String?, viewId: String? = null): String? {
        val text = label?.trim().orEmpty()
        val lowered = text.lowercase()
        if (lowered in nonActionLabels) return null
        if (text.isNotEmpty()) {
            for ((word, regex) in wordRegexCache) {
                if (word.any { it.code > 127 }) {
                    if (text.startsWith(word) || text.endsWith(word) || text.length <= 12 && text.contains(word)) {
                        return word
                    }
                } else {
                    for (match in regex.findAll(text)) {
                        if (text.length <= 32 || match.range.first == 0 || match.range.last == text.lastIndex) {
                            return word
                        }
                    }
                }
            }
        }
        return idWords(viewId).firstOrNull { it in confirmIdWords }
    }

    fun isSecretField(hint: String?, description: String?, viewId: String?, isPassword: Boolean): Boolean {
        if (isPassword) return true
        for (value in listOf(hint, description)) {
            val text = value?.lowercase() ?: continue
            if (secretWords.any { text.contains(it) }) return true
        }
        return idWords(viewId).any { it in secretIdWords }
    }

    fun idWords(viewId: String?): List<String> {
        if (viewId.isNullOrBlank()) return emptyList()
        val tail = viewId.substringAfterLast(":id/").substringAfterLast('/')
        val words = mutableListOf<String>()
        val current = StringBuilder()
        fun flush() {
            if (current.isNotEmpty()) {
                words.add(current.toString().lowercase())
                current.setLength(0)
            }
        }
        for ((index, ch) in tail.withIndex()) {
            when {
                !ch.isLetterOrDigit() -> flush()
                ch.isUpperCase() && index > 0 && tail[index - 1].isLowerCase() -> {
                    flush()
                    current.append(ch)
                }
                else -> current.append(ch)
            }
        }
        flush()
        return words + words.zipWithNext { a, b -> a + b }
    }
}
