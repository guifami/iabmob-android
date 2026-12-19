package io.github.guifami.iabmob.account

import androidx.annotation.StringRes
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.clearText
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.github.guifami.iabmob.R
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private const val SHORTEST_PASSWORD = 8
private val EMAIL = Regex("""[^\s@]+@[^\s@]+\.[^\s@]+""")

enum class AccountProblem(
    @param:StringRes val text: Int,
) {
    EMAIL(R.string.error_email),
    PASSWORD(R.string.error_password),
    CREDENTIALS(R.string.error_credentials),
    TAKEN(R.string.error_taken),
}

data class AccountForm(
    val registering: Boolean = false,
    val email: String = "",
    val busy: Boolean = false,
    val problem: AccountProblem? = null,
)

/** The app opens in OPENING, while it reads the file that says whether somebody is logged in. */
enum class Session { OPENING, LOGGED_OUT, LOGGED_IN }

class AccountViewModel(
    private val accounts: Accounts,
) : ViewModel() {
    private val _form = MutableStateFlow(AccountForm())
    val form: StateFlow<AccountForm> = _form.asStateFlow()

    /** Apart from the form because the password field edits its own text. */
    val password = TextFieldState()

    val session: StateFlow<Session> =
        accounts.loggedIn
            .map { if (it == null) Session.LOGGED_OUT else Session.LOGGED_IN }
            .stateIn(viewModelScope, SharingStarted.Eagerly, Session.OPENING)

    fun email(text: String) = _form.update { it.copy(email = text, problem = null) }

    fun switch() {
        password.clearText()
        _form.update { AccountForm(registering = !it.registering, email = it.email) }
    }

    fun submit() {
        val now = _form.value
        if (now.busy) return
        val secret = password.text.toString()
        val invalid = if (now.registering) problemWith(now.email, secret) else null
        if (invalid != null) {
            _form.update { it.copy(problem = invalid) }
            return
        }
        _form.update { it.copy(busy = true, problem = null) }
        viewModelScope.launch {
            val problem =
                if (now.registering) {
                    AccountProblem.TAKEN.takeUnless { accounts.register(now.email, secret) }
                } else {
                    AccountProblem.CREDENTIALS.takeUnless { accounts.logIn(now.email, secret) }
                }
            if (problem == null) password.clearText()
            _form.update { if (problem == null) AccountForm() else it.copy(busy = false, problem = problem) }
        }
    }

    fun logOut() {
        viewModelScope.launch { accounts.logOut() }
    }

    private fun problemWith(
        email: String,
        password: String,
    ): AccountProblem? =
        when {
            !EMAIL.matches(email.trim()) -> AccountProblem.EMAIL
            password.length < SHORTEST_PASSWORD -> AccountProblem.PASSWORD
            else -> null
        }
}
