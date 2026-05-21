import android.app.Dialog
import android.content.Context
import android.view.LayoutInflater
import android.widget.RadioGroup
import androidx.appcompat.app.AlertDialog
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class LanguageSwitchDialog(private val mContext: Context) {
    private var dialog: Dialog? = null

    fun show() {
        val view = LayoutInflater.from(mContext).inflate(R.layout.dialog_language_switch, null)
        val radioGroup = view.findViewById<RadioGroup>(R.id.rg_lang)

        dialog = AlertDialog.Builder(mContext)
            .setView(view)
            .create()
        dialog?.show()

        radioGroup.setOnCheckedChangeListener { _, checkedId ->
            val selectCode = when(checkedId){
                R.id.rb_zh_cn -> SupportLanguage.ZH_CN.code
                R.id.rb_zh_tw -> SupportLanguage.ZH_TW.code
                R.id.rb_en -> SupportLanguage.EN.code
                else -> SupportLanguage.ZH_CN.code
            }
            CoroutineScope(Dispatchers.IO).launch {
                saveLanguage(mContext, selectCode)
                withContext(Dispatchers.Main){
                    dialog?.dismiss()
                    android.os.Process.killProcess(android.os.Process.myPid())
                }
            }
        }
    }
}