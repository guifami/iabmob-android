package io.github.guifami.iabmob.account

import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import io.github.guifami.iabmob.MainThread
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

class AccountViewModelTest {
    @get:Rule
    val mainThread = MainThread()

    @get:Rule
    val folder = TemporaryFolder()

    private val file by lazy { File(folder.root, "accounts.preferences_pb") }
    private val passwords = Passwords(rounds = 1_000)
    private val accounts by lazy {
        Accounts(PreferenceDataStoreFactory.create { file }, passwords, Dispatchers.Unconfined)
    }
    private val screen by lazy { AccountViewModel(accounts) }

    private fun fill(
        email: String,
        password: String,
        registering: Boolean = screen.form.value.registering,
    ) {
        if (screen.form.value.registering != registering) screen.switch()
        screen.email(email)
        screen.password.setTextAndPlaceCursorAtEnd(password)
        screen.submit()
    }

    private fun waitFor(session: Session) = runBlocking { screen.session.first { it == session } }

    /** The session opens a moment before the form is free again. */
    private fun waitForTheForm() = runBlocking { screen.form.first { !it.busy } }

    private fun waitFor(problem: AccountProblem) = runBlocking { screen.form.first { it.problem == problem } }

    @Test
    fun `registers, leaves and comes back`() {
        waitFor(Session.LOGGED_OUT)

        fill("Ana@Exemplo.com", "segredo-da-ana", registering = true)
        waitFor(Session.LOGGED_IN)
        assertEquals("ana@exemplo.com", runBlocking { accounts.loggedIn.first() })

        screen.logOut()
        waitFor(Session.LOGGED_OUT)
        assertEquals(AccountForm(), waitForTheForm())

        fill(" ana@exemplo.com ", "segredo-da-ana")
        waitFor(Session.LOGGED_IN)
        assertEquals(AccountForm(), waitForTheForm())
    }

    @Test
    fun `refuses a wrong password and an unknown e-mail with the same words`() {
        runBlocking { accounts.register("ana@exemplo.com", "segredo-da-ana") }
        screen.logOut()
        waitFor(Session.LOGGED_OUT)

        fill("ana@exemplo.com", "outra-senha")
        assertFalse(waitFor(AccountProblem.CREDENTIALS).busy)

        fill("bia@exemplo.com", "segredo-da-ana")
        waitFor(AccountProblem.CREDENTIALS)
        assertEquals(Session.LOGGED_OUT, screen.session.value)
    }

    @Test
    fun `an e-mail has one account only`() {
        runBlocking { accounts.register("ana@exemplo.com", "segredo-da-ana") }

        fill("ana@exemplo.com", "tentando-trocar", registering = true)
        waitFor(AccountProblem.TAKEN)

        assertTrue(runBlocking { accounts.logIn("ana@exemplo.com", "segredo-da-ana") })
    }

    @Test
    fun `checks the form before creating the account`() {
        fill("ana", "segredo-da-ana", registering = true)
        assertEquals(AccountProblem.EMAIL, screen.form.value.problem)

        fill("ana@exemplo.com", "curta")
        assertEquals(AccountProblem.PASSWORD, screen.form.value.problem)

        screen.switch()
        assertEquals(AccountForm(email = "ana@exemplo.com"), screen.form.value)
    }

    @Test
    fun `a second tap does not submit twice`() {
        fill("ana@exemplo.com", "segredo-da-ana", registering = true)
        screen.submit()
        screen.submit()

        waitFor(Session.LOGGED_IN)
        assertEquals(AccountForm(), waitForTheForm())
    }

    @Test
    fun `the password is never on the disk`() {
        runBlocking { accounts.register("ana@exemplo.com", "segredo-da-ana") }

        assertFalse("segredo-da-ana" in file.readText(Charsets.ISO_8859_1))
        assertNotEquals(passwords.hash("segredo-da-ana"), passwords.hash("segredo-da-ana"))
    }
}
