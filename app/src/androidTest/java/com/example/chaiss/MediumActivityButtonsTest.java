package com.example.chaiss;

import androidx.test.espresso.Espresso;
import androidx.test.ext.junit.rules.ActivityScenarioRule;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;

@RunWith(AndroidJUnit4.class)
public class MediumActivityButtonsTest {

    @Rule
    public ActivityScenarioRule<MediumActivity> activityRule =
            new ActivityScenarioRule<>(MediumActivity.class);

    @Test
    public void testColorSelectionDialogAppearsOnLaunch_Medium() {
        Espresso.onView(withText("Choose Your Color")).check(matches(isDisplayed()));
        Espresso.onView(withText("White")).check(matches(isDisplayed()));
        Espresso.onView(withText("Black")).check(matches(isDisplayed()));
    }

    @Test
    public void testSelectWhiteStartsGame_Medium() {
        Espresso.onView(withText("White")).perform(click());
        Espresso.onView(withId(R.id.chess_board)).check(matches(isDisplayed()));
    }

    @Test
    public void testSelectBlackStartsGame_Medium() {
        Espresso.onView(withText("Black")).perform(click());
        Espresso.onView(withId(R.id.chess_board)).check(matches(isDisplayed()));
    }

    @Test
    public void testOptionsButtonDisplayed_Medium() {
        Espresso.onView(withText("White")).perform(click());
        Espresso.onView(withId(R.id.options_button)).check(matches(isDisplayed()));
    }

    @Test
    public void testOptionsMenuOpensAndButtonsVisible_Medium() {
        Espresso.onView(withText("White")).perform(click());
        Espresso.onView(withId(R.id.options_button)).perform(click());
        Espresso.onView(withId(R.id.overlay_container)).check(matches(isDisplayed()));
        Espresso.onView(withId(R.id.overlay_menu)).check(matches(isDisplayed()));
        Espresso.onView(withId(R.id.btn_settings)).check(matches(isDisplayed()));
        Espresso.onView(withId(R.id.btn_main_menu)).check(matches(isDisplayed()));
    }

    @Test
    public void testBackButtonWorks_Medium() {
        Espresso.onView(withText("White")).perform(click());
        Espresso.onView(withId(R.id.back_arrow)).check(matches(isDisplayed()));
        Espresso.onView(withId(R.id.back_arrow)).perform(click());
    }

    @Test
    public void testOptionsMenuSettings_Medium() {
        Espresso.onView(withText("Black")).perform(click());
        Espresso.onView(withId(R.id.options_button)).perform(click());
        Espresso.onView(withText("Settings")).perform(click());
    }

    @Test
    public void testOptionsMenuMainMenu_Medium() {
        Espresso.onView(withText("Black")).perform(click());
        Espresso.onView(withId(R.id.options_button)).perform(click());
        Espresso.onView(withText("Main Menu")).perform(click());
    }

}
