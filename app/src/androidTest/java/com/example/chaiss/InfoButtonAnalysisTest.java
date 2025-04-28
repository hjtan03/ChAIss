package com.example.chaiss;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withText;

import androidx.test.ext.junit.rules.ActivityScenarioRule;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

@RunWith(AndroidJUnit4.class)
public class InfoButtonAnalysisTest {

    @Rule
    public ActivityScenarioRule<AnalysisActivity> activityRule =
            new ActivityScenarioRule<>(AnalysisActivity.class);

    @Test
    public void clickInfoButton_opensInstructionsDialog() {
        // Tap the info button
        onView(withId(R.id.info_button)).perform(click());

        onView(withText("Instructions"))
                .check(matches(isDisplayed()));
    }
}
