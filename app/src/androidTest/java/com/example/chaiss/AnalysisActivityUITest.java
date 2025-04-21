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
public class AnalysisActivityUITest {

    @Rule
    public ActivityScenarioRule<MainMenu> activityRule =
            new ActivityScenarioRule<>(MainMenu.class);

    @Test
    public void testAnalysisButtonIsDisplayed() {
        Espresso.onView(withId(R.id.button6)).check(matches(isDisplayed()));
    }

    @Test
    public void testToolbarAndBackArrowDisplayed() {
        Espresso.onView(withId(R.id.button6)).perform(click());
        Espresso.onView(withId(R.id.toolbar)).check(matches(isDisplayed()));
        Espresso.onView(withId(R.id.back_arrow)).check(matches(isDisplayed()));
    }

    @Test
    public void testChessBoardIsDisplayed() {
        Espresso.onView(withId(R.id.button6)).perform(click());
        Espresso.onView(withId(R.id.chess_board)).check(matches(isDisplayed()));
    }

    @Test
    public void testAnalysisFeatureButtons() {
        Espresso.onView(withId(R.id.button6)).perform(click());
        Espresso.onView(withId(R.id.analyze_button)).check(matches(isDisplayed()))
                .check(matches(withText("Analyze Position")));
        Espresso.onView(withId(R.id.lock_button)).check(matches(isDisplayed()))
                .check(matches(withText("Lock")));
        Espresso.onView(withId(R.id.toggle_mode_button)).check(matches(isDisplayed()))
                .check(matches(withText("Free Move Mode")));
        Espresso.onView(withId(R.id.flip_button)).check(matches(isDisplayed()));
    }

    @Test
    public void testEvaluationLabelsAreDisplayed() {
        Espresso.onView(withId(R.id.button6)).perform(click());
        Espresso.onView(withId(R.id.analysis_text)).check(matches(isDisplayed()))
                .check(matches(withText("Evaluation:")));
        Espresso.onView(withId(R.id.pawn_structure_text)).check(matches(isDisplayed()));
        Espresso.onView(withId(R.id.piece_development_text)).check(matches(isDisplayed()));
        Espresso.onView(withId(R.id.king_safety_text)).check(matches(isDisplayed()));
    }

    @Test
    public void testEvaluationScoreInitiallyEmpty() {
        Espresso.onView(withId(R.id.button6)).perform(click());
        Espresso.onView(withId(R.id.evaluation_score_text)).check(matches(withText("")));
    }

    @Test
    public void testExtraButtonsAreDisplayed() {
        Espresso.onView(withId(R.id.button6)).perform(click());
        Espresso.onView(withId(R.id.imageButton2)).check(matches(isDisplayed())); // Settings
        Espresso.onView(withId(R.id.reset_button)).check(matches(isDisplayed()));
        Espresso.onView(withId(R.id.add_piece_button)).check(matches(isDisplayed()));
        Espresso.onView(withId(R.id.delete_piece_button)).check(matches(isDisplayed()));
        Espresso.onView(withId(R.id.info_button)).check(matches(isDisplayed()));
    }

    @Test
    public void testFlipButtonAction() {
        Espresso.onView(withId(R.id.button6)).perform(click());
        Espresso.onView(withId(R.id.flip_button)).perform(click());
    }


    @Test
    public void testResetButtonAction() {
        Espresso.onView(withId(R.id.button6)).perform(click());
        Espresso.onView(withId(R.id.reset_button)).perform(click());
    }

    @Test
    public void testAddPieceButtonAction() {
        Espresso.onView(withId(R.id.button6)).perform(click());
        Espresso.onView(withId(R.id.add_piece_button)).perform(click());
    }

    @Test
    public void testDeletePieceButtonAction() {
        Espresso.onView(withId(R.id.button6)).perform(click());
        Espresso.onView(withId(R.id.delete_piece_button)).perform(click());
    }

    @Test
    public void testLayoutSpacing() {
        Espresso.onView(withId(R.id.button6)).perform(click());
        Espresso.onView(withId(R.id.chess_board)).check(matches(isDisplayed()));
    }

}
