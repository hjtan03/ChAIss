package com.example.chaiss;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.intent.Intents.intended;
import static androidx.test.espresso.intent.matcher.IntentMatchers.hasComponent;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;

import androidx.test.espresso.intent.Intents;
import androidx.test.ext.junit.rules.ActivityScenarioRule;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

@RunWith(AndroidJUnit4.class)
public class CustomizeBoardBackArrowTest {

    @Rule
    public ActivityScenarioRule<SettingsActivity> activityRule =
            new ActivityScenarioRule<>(SettingsActivity.class);

    @Before
    public void setup() {
        Intents.init();
    }

    @Test
    public void testBackArrowReturnsToSettingsActivity() {
        // Open CustomizeBoardActivity from SettingsActivity
        onView(withId(R.id.button4)).perform(click());

        // Press the back arrow in CustomizeBoardActivity
        onView(withId(R.id.imageButtonBack)).perform(click());

        // Check we're back in SettingsActivity by verifying a view there
        onView(withId(R.id.button3)).check(matches(isDisplayed()));  // button3 = sound button
    }
}
