package io.github.guifami.iabmob.account

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

/** The accounts of this device. Nothing leaves it. */
class Accounts(
    private val store: DataStore<Preferences>,
    private val passwords: Passwords,
    private val heavyWork: CoroutineDispatcher = Dispatchers.Default,
) {
    /** The e-mail of who is logged in, or null. */
    val loggedIn: Flow<String?> = store.data.map { it[SESSION] }

    /** Creates the account and logs in. False when the e-mail already has one. */
    suspend fun register(
        email: String,
        password: String,
    ): Boolean {
        val hash = withContext(heavyWork) { passwords.hash(password) }
        var created = false
        store.edit { saved ->
            created = account(email) !in saved
            if (created) {
                saved[account(email)] = hash
                saved[SESSION] = normalized(email)
            }
        }
        return created
    }

    /** False when the e-mail has no account or the password is another one. */
    suspend fun logIn(
        email: String,
        password: String,
    ): Boolean {
        val saved = store.data.first()[account(email)] ?: return false
        val right = withContext(heavyWork) { passwords.matches(password, saved) }
        if (right) store.edit { it[SESSION] = normalized(email) }
        return right
    }

    suspend fun logOut() {
        store.edit { it -= SESSION }
    }

    private fun account(email: String) = stringPreferencesKey("account:${normalized(email)}")

    private fun normalized(email: String) = email.trim().lowercase()

    private companion object {
        val SESSION = stringPreferencesKey("session")
    }
}
