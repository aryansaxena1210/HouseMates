package com.example.androidexample

import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.action.ViewActions.*
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.ViewMatchers.*
import androidx.test.ext.junit.rules.ActivityScenarioRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.filters.LargeTest
import com.example.androidexample.features.user.activity.loginpage
import org.hamcrest.CoreMatchers.startsWith
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
@LargeTest
class EdgarSystemTest {

    @get:Rule
    val loginRule = ActivityScenarioRule(loginpage::class.java)

    // From your real backend data
    private val VALID_EMAIL = "Edgar@outlook.com"
    private val VALID_PASSWORD = "Edgar"

    private val INVALID_EMAIL = "doesnotexist@example.com"
    private val INVALID_PASSWORD = "wrongpassword"

    /**
     * 1) Empty fields -> shows "Please fill in both fields"
     */
    @Test
    fun login_withEmptyFields_showsValidationToast() {
        // Click Log in with both fields empty
        onView(withId(R.id.button)).perform(click())

        // Just look for the text; no special root matching
        onView(withText("Please fill in both fields"))
            .check(matches(isDisplayed()))
    }

    /**
     * 2) Invalid credentials -> "Login failed: <code>"
     */
    @Test
    fun login_withInvalidCredentials_showsLoginFailedToast() {
        onView(withId(R.id.editTextTextEmailAddress))
            .perform(click(), replaceText(INVALID_EMAIL), closeSoftKeyboard())
        onView(withId(R.id.editTextTextPassword))
            .perform(click(), replaceText(INVALID_PASSWORD), closeSoftKeyboard())

        onView(withId(R.id.button)).perform(click())

        // Give backend a moment to respond and Toast to appear
        Thread.sleep(3000)

        onView(withText(startsWith("Login failed")))
            .check(matches(isDisplayed()))
    }

    /**
     * 3) Valid credentials -> "Login Successful"
     */
    @Test
    fun login_withValidCredentials_showsSuccessToast() {
        onView(withId(R.id.editTextTextEmailAddress))
            .perform(click(), replaceText(VALID_EMAIL), closeSoftKeyboard())
        onView(withId(R.id.editTextTextPassword))
            .perform(click(), replaceText(VALID_PASSWORD), closeSoftKeyboard())

        onView(withId(R.id.button)).perform(click())

        // Wait for network + Toast
        Thread.sleep(3000)

        onView(withText("Login Successful"))
            .check(matches(isDisplayed()))
    }

    /**
     * 4) "Create an account" -> opens SignUp (title "Create account")
     */
    @Test
    fun clickingSignUpButton_opensSignUpScreen() {
        onView(withId(R.id.buttonSignUp)).perform(click())

        onView(withText("Create account"))
            .check(matches(isDisplayed()))
    }
}