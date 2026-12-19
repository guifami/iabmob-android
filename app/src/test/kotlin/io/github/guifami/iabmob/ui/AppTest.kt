package io.github.guifami.iabmob.ui

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import io.github.guifami.iabmob.BuildConfig
import io.github.guifami.iabmob.MainActivity
import org.junit.Assume.assumeTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** The whole app, from the first screen, in the demonstration. */
@RunWith(RobolectricTestRunner::class)
class AppTest {
    @get:Rule
    val app = createAndroidComposeRule<MainActivity>()

    /** With a key of your own, the app opens the map of Google, which only works on a device. */
    @Before
    fun onlyInTheDemonstration() = assumeTrue(BuildConfig.MAPS_API_KEY.isEmpty())

    private fun tap(text: String) = app.onNodeWithText(text).performClick()

    private fun waitFor(text: String) =
        app.waitUntil(timeoutMillis = 20_000) { app.onAllNodes(hasText(text)).fetchSemanticsNodes().isNotEmpty() }

    private fun register() {
        waitFor("Entre na sua conta")
        tap("Não tem conta? Crie aqui")
        app.onNodeWithText("E-mail").performTextInput("ana@exemplo.com")
        app.onNodeWithText("Senha").performTextInput("segredo-da-ana")
        tap("Registrar")
        waitFor("Calcular rota")
    }

    @Test
    fun `compares the three routes of a trip`() {
        register()

        tap("Resultados")
        app.onNodeWithText("Nenhuma rota ainda").assertIsDisplayed()
        tap("Rotas")
        tap("Calcular rota")

        waitFor("Pinacoteca de São Paulo até Cinemateca Brasileira")
        app.onNodeWithText("Mais rápida").assertIsSelected()
        app.onNodeWithText("R$ 11,06", substring = true).assertIsDisplayed()

        tap("Mais barata")
        app.onNodeWithText("R$ 4,40", substring = true).assertIsDisplayed()
        app.onNodeWithText("Público", substring = true).assertIsDisplayed()

        tap("Mais verde")
        app.onNodeWithText("Bicicleta", substring = true).assertIsDisplayed()
        app.onNodeWithText("Grátis", substring = true).assertIsDisplayed()
    }

    @Test
    fun `going back leaves the results and not the app`() {
        register()
        tap("Calcular rota")
        waitFor("Mais rápida")

        app.runOnUiThread { app.activity.onBackPressedDispatcher.onBackPressed() }

        app.onNodeWithText("Calcular rota").assertIsDisplayed()
    }

    @Test
    fun `logging out returns to the first screen`() {
        register()
        tap("Sair")

        waitFor("Entre na sua conta")
        app.onNodeWithText("E-mail").performTextInput("ana@exemplo.com")
        app.onNodeWithText("Senha").performTextInput("senha-errada")
        tap("Entrar")

        waitFor("E-mail ou senha incorretos.")
    }
}
