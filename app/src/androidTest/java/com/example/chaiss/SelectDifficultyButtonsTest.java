package com.example.chaiss;

import androidx.test.espresso.Espresso;
import androidx.test.ext.junit.rules.ActivityScenarioRule;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;

@RunWith(AndroidJUnit4.class)
public class SelectDifficultyButtonsTest {
    @Rule
    public ActivityScenarioRule<SelectDifficultyActivity> activityRule =
            new ActivityScenarioRule<>(SelectDifficultyActivity.class);

    @Test
    public void testDifficultyButtonsDisplayed() {
        Espresso.onView(withText("Easy")).check(matches(isDisplayed()));
        Espresso.onView(withText("Medium")).check(matches(isDisplayed()));
        Espresso.onView(withText("Hard")).check(matches(isDisplayed()));
    }

    @Test
    public void testBackArrowDisplayed() {
        Espresso.onView(withId(R.id.imageButtonBack)).check(matches(isDisplayed()));
    }

    @Test
    public void testSettingsIconDisplayed() {
        Espresso.onView(withId(R.id.imageButton)).check(matches(isDisplayed()));
    }
}
