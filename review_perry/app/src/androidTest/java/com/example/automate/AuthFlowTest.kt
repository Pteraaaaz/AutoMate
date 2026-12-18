package com.example.automate

import android.content.Intent
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.Espresso.pressBack
import androidx.test.espresso.action.ViewActions.click
import androidx.test.espresso.action.ViewActions.closeSoftKeyboard
import androidx.test.espresso.action.ViewActions.replaceText
import androidx.test.espresso.action.ViewActions.scrollTo
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.ViewMatchers.*
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.automate.auth.AuthActivity
import org.hamcrest.CoreMatchers.containsString
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class AuthFlowTest {
    private fun launch() = ActivityScenario.launch<AuthActivity>(Intent(ApplicationProvider.getApplicationContext(), AuthActivity::class.java))
    private fun fill(id: Int, value: String) { onView(withId(id)).perform(scrollTo(), replaceText(value), closeSoftKeyboard()) }
    private fun tap(id: Int) { onView(withId(id)).perform(scrollTo(), click()) }

    @Test fun loginValidationAndModeSwitch() {
        launch().use {
            tap(R.id.welcome_login)
            tap(R.id.login_submit)
            onView(withText(containsString("Masukkan nomor Indonesia"))).check(matches(isDisplayed()))
            fill(R.id.login_identity, "081234567890")
            tap(R.id.login_submit)
            onView(withText("Kata sandi minimal 8 karakter.")).check(matches(isDisplayed()))
            tap(R.id.mode_email)
            fill(R.id.login_identity, "salah")
            tap(R.id.login_submit)
            onView(withText("Masukkan alamat email yang valid.")).check(matches(isDisplayed()))
        }
    }

    @Test fun registerRetainsFormAndOtpCompletesDemo() {
        launch().use { scenario ->
            tap(R.id.welcome_login)
            tap(R.id.to_register)
            fill(R.id.register_name, "Dimas Pratama")
            fill(R.id.register_phone, "81234567890")
            fill(R.id.register_email, "dimas@example.com")
            fill(R.id.register_password, "MobilAman123!")
            tap(R.id.register_submit)
            onView(withId(R.id.consent_error)).check(matches(isDisplayed()))
            tap(R.id.consent)
            tap(R.id.garage_toggle)
            fill(R.id.vehicle_name, "Toyota Avanza")
            tap(R.id.register_submit)
            scenario.recreate()
            tap(R.id.otp_change)
            onView(withId(R.id.register_name)).check(matches(withText("Dimas Pratama")))
            onView(withId(R.id.register_password)).check(matches(withText("MobilAman123!")))
            onView(withId(R.id.vehicle_name)).check(matches(withText("Toyota Avanza")))
            tap(R.id.register_submit)
            fill(R.id.otp_code, "123456")
            tap(R.id.otp_verify)
            onView(withText("Simulasi pendaftaran selesai")).check(matches(isDisplayed()))
        }
    }

    @Test fun welcomeAndLoginBackNavigation() {
        launch().use { scenario ->
            onView(withId(R.id.welcome_login)).check(matches(isDisplayed()))
            tap(R.id.welcome_login)
            onView(withId(R.id.auth_back)).perform(click())
            onView(withId(R.id.welcome_register)).check(matches(isDisplayed()))
            tap(R.id.welcome_register)
            onView(withId(R.id.auth_back)).perform(click())
            onView(withId(R.id.welcome_login)).check(matches(isDisplayed()))
            tap(R.id.welcome_register)
            tap(R.id.to_login)
            scenario.recreate()
            onView(withId(R.id.login_identity)).check(matches(isDisplayed()))
            pressBack()
            onView(withId(R.id.welcome_login)).check(matches(isDisplayed()))
        }
    }
}
