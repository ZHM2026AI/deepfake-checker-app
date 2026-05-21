enum class SupportLanguage(val code: String, val name: String) {
    ZH_CN("zh-CN", "简体中文"),
    ZH_TW("zh-TW", "繁体中文"),
    EN("en", "English");

    companion object {
        fun getByCode(code: String): SupportLanguage = values().first { it.code == code }
    }
}