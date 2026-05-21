import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore("lang_setting")
private val LANG_KEY = stringPreferencesKey("select_lang_code")

suspend fun saveLanguage(context: Context, code: String) {
    context.dataStore.edit { it[LANG_KEY] = code }
}

fun getLanguageFlow(context: Context) = context.dataStore.data.map {
    it[LANG_KEY] ?: SupportLanguage.ZH_CN.code
}