package cl.kaiju.appkaiju

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.test.ext.junit.runners.AndroidJUnit4
import cl.kaiju.appkaiju.ui.screen.login.PantallaLogin
import cl.kaiju.appkaiju.ui.theme.KaijuDevCatTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class LoginScreenUiTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun loginScreen_displaysTitleAndFields() {
        // Renderizar la pantalla de inicio de sesión (interfaz de usuario)
        composeTestRule.setContent {
            KaijuDevCatTheme {
                PantallaLogin()
            }
        }

        // Verificamos que los elementos visuales principales de la interfaz aparezcan en pantalla
        composeTestRule.onNodeWithText("Kaiju Store").assertIsDisplayed()
        composeTestRule.onNodeWithText("Iniciar Sesión").assertIsDisplayed()
        composeTestRule.onNodeWithText("Correo Electrónico").assertIsDisplayed()
    }
}
