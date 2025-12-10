package com.example.androidexample;

import androidx.test.espresso.Espresso;
import androidx.test.espresso.action.ViewActions;
import androidx.test.espresso.assertion.ViewAssertions;
import androidx.test.espresso.matcher.ViewMatchers;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.rule.ActivityTestRule;

import com.example.androidexample.features.user.activity.loginpage;

import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

@RunWith(AndroidJUnit4.class)
public class ShagunSystemTest {

    @Rule
    public ActivityTestRule<loginpage> activityRule =
            new ActivityTestRule<>(loginpage.class);

    // test 1 LOGIN
    @Test
    public void loginNavigatesToEvents() {

        Espresso.onView(ViewMatchers.withId(R.id.editTextTextEmailAddress))
                .perform(ViewActions.typeText("shagun@outlook.com"), ViewActions.closeSoftKeyboard());

        Espresso.onView(ViewMatchers.withId(R.id.editTextTextPassword))
                .perform(ViewActions.typeText("shagun"), ViewActions.closeSoftKeyboard());

        Espresso.onView(ViewMatchers.withId(R.id.button))
                .perform(ViewActions.click());

        Espresso.onView(ViewMatchers.withText("Profile"))
                .check(ViewAssertions.matches(ViewMatchers.isDisplayed()));
    }

    // test 2 SIGN UP
    @Test
    public void createAccountWorks() {

        Espresso.onView(ViewMatchers.withId(R.id.buttonSignUp))
                .perform(ViewActions.click());

        Espresso.onView(ViewMatchers.withId(R.id.editTextName))
                .perform(ViewActions.typeText("Shagun"), ViewActions.closeSoftKeyboard());

        Espresso.onView(ViewMatchers.withId(R.id.editTextEmail))
                .perform(ViewActions.typeText("shagun@outlook.com"), ViewActions.closeSoftKeyboard());

        Espresso.onView(ViewMatchers.withId(R.id.editTextPassword))
                .perform(ViewActions.typeText("shagun"), ViewActions.closeSoftKeyboard());

        Espresso.onView(ViewMatchers.withText("Create"))
                .perform(ViewActions.click());

        Espresso.onView(ViewMatchers.withText("Account created"))
                .check(ViewAssertions.matches(ViewMatchers.isDisplayed()));
    }

    // test 3 NAVIGATION TEST
    @Test
    public void navigateBetweenTabs() {

        Espresso.onView(ViewMatchers.withText("Tasks"))
                .perform(ViewActions.click());
        Espresso.onView(ViewMatchers.withText("My Tasks"))
                .check(ViewAssertions.matches(ViewMatchers.isDisplayed()));

        Espresso.onView(ViewMatchers.withText("Profile"))
                .perform(ViewActions.click());
        Espresso.onView(ViewMatchers.withText("My Profile"))
                .check(ViewAssertions.matches(ViewMatchers.isDisplayed()));
    }

    // test4 -  sned message in chat
    @Test
    public void sendChatMessage() {

        Espresso.onView(ViewMatchers.withText("Chat"))
                .perform(ViewActions.click());

        Espresso.onView(ViewMatchers.withHint("Type a message…"))
                .perform(ViewActions.typeText("Hello team!"), ViewActions.closeSoftKeyboard());

        Espresso.onView(ViewMatchers.withText("Send"))
                .perform(ViewActions.click());

        Espresso.onView(ViewMatchers.withText("Hello team!"))
                .check(ViewAssertions.matches(ViewMatchers.isDisplayed()));
    }
}

