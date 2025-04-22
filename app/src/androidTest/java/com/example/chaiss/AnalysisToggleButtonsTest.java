package com.example.chaiss;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;
import static androidx.test.espresso.assertion.ViewAssertions.matches;

import androidx.test.ext.junit.rules.ActivityScenarioRule;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

@RunWith(AndroidJUnit4.class)
public class AnalysisToggleButtonsTest {

    @Rule
    public ActivityScenarioRule<AnalysisActivity> activityRule =
            new ActivityScenarioRule<>(AnalysisActivity.class);

    @Test
    public void toggleFreeMoveModeAndLegalMoveMode() {
        onView(withId(R.id.toggle_mode_button))
                .check(matches(withText("Free Move Mode")));
        onView(withId(R.id.toggle_mode_button)).perform(click());

        onView(withId(R.id.toggle_mode_button))
                .check(matches(withText("Legal Move Mode")));

        onView(withId(R.id.toggle_mode_button)).perform(click());
        onView(withId(R.id.toggle_mode_button))
                .check(matches(withText("Free Move Mode")));
    }

    @Test
    public void toggleLockAndUnlock() {
        onView(withId(R.id.lock_button))
                .check(matches(withText("Lock")));
        onView(withId(R.id.lock_button)).perform(click());

        onView(withId(R.id.lock_button))
                .check(matches(withText("Unlock")));

        onView(withId(R.id.lock_button)).perform(click());
        onView(withId(R.id.lock_button))
                .check(matches(withText("Lock")));
    }
}
