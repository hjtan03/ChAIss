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
public class PlayActivityButtonsTest {

    @Rule
    public ActivityScenarioRule<PlayActivity> activityRule =
            new ActivityScenarioRule<>(PlayActivity.class);

    @Test
    public void testColorSelectionDialogAppearsOnLaunch() {
        Espresso.onView(withText("Choose Your Color")).check(matches(isDisplayed()));
        Espresso.onView(withText("White")).check(matches(isDisplayed()));
        Espresso.onView(withText("Black")).check(matches(isDisplayed()));
    }

    @Test
    public void testSelectWhiteStartsGame() {
        Espresso.onView(withText("White")).perform(click());
        Espresso.onView(withId(R.id.chess_board)).check(matches(isDisplayed()));
    }

    @Test
    public void testSelectBlackStartsGame() {
        Espresso.onView(withText("Black")).perform(click());
        Espresso.onView(withId(R.id.chess_board)).check(matches(isDisplayed()));
    }

    @Test
    public void testToolbarAndBackArrowDisplayed() {
        Espresso.onView(withText("White")).perform(click());
        Espresso.onView(withId(R.id.toolbar)).check(matches(isDisplayed()));
        Espresso.onView(withId(R.id.back_arrow)).check(matches(isDisplayed()));
    }

    @Test
    public void testBackArrowNavigatesBack() {
        Espresso.onView(withText("White")).perform(click());
        Espresso.onView(withId(R.id.back_arrow)).perform(click());
    }

    @Test
    public void testChessBoardDisplayed() {
        Espresso.onView(withText("White")).perform(click());
        Espresso.onView(withId(R.id.chess_board)).check(matches(isDisplayed()));
    }

    @Test
    public void testOptionsButtonDisplayed() {
        Espresso.onView(withText("White")).perform(click());
        Espresso.onView(withId(R.id.options_button)).check(matches(isDisplayed()));
    }

    @Test
    public void testOptionsMenuOpensAndButtonsVisible() {
        Espresso.onView(withText("White")).perform(click());
        Espresso.onView(withId(R.id.options_button)).perform(click());
        Espresso.onView(withId(R.id.overlay_container)).check(matches(isDisplayed()));
        Espresso.onView(withId(R.id.overlay_menu)).check(matches(isDisplayed()));
        Espresso.onView(withId(R.id.btn_settings)).check(matches(isDisplayed()));
        Espresso.onView(withId(R.id.btn_main_menu)).check(matches(isDisplayed()));
    }
    @Test
    public void testMoveFeedRecyclerViewDisplayed() {
        Espresso.onView(withText("White")).perform(click());
        Espresso.onView(withId(R.id.move_feed_recycler_view)).check(matches(isDisplayed()));
    }

    @Test
    public void testSettingsButtonInOverlay() {
        Espresso.onView(withText("White")).perform(click());
        Espresso.onView(withId(R.id.options_button)).perform(click());
        Espresso.onView(withId(R.id.btn_settings)).perform(click());
    }

    @Test
    public void testMainMenuButtonInOverlay() {
        Espresso.onView(withText("White")).perform(click());
        Espresso.onView(withId(R.id.options_button)).perform(click());
        Espresso.onView(withId(R.id.btn_main_menu)).perform(click());
    }
}
