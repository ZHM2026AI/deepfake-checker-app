import android.content.Context
import kotlinx.coroutines.runBlocking

open class BaseActivity : AppCompatActivity() {
    override fun attachBaseContext(newBase: Context?) {
        val savedLangCode = runBlocking {
            newBase?.let { getLanguageFlow(it).first() } ?: SupportLanguage.ZH_CN.code
        }
        super.attachBaseContext(LanguageUtil.setAppLanguage(newBase!!, savedLangCode))
    }
}{\rtf1}