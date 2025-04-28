package com.example.chaiss;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.intent.Intents.intended;
import static androidx.test.espresso.intent.matcher.IntentMatchers.hasComponent;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;

import androidx.test.espresso.intent.Intents;
import androidx.test.ext.junit.rules.ActivityScenarioRule;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

@RunWith(AndroidJUnit4.class)
public class SettingsActivityAllTests {

    @Rule
    public ActivityScenarioRule<SettingsActivity> activityScenarioRule =
            new ActivityScenarioRule<>(SettingsActivity.class);

    @Before
    public void setup() {
        Intents.init();
    }

    @After
    public void tearDown() {
        Intents.release();
    }

    @Test
    public void testCustomizeBoardButtonOpensCustomizeBoardActivity() {
        onView(withId(R.id.button4)).perform(click());
        intended(hasComponent(CustomizeBoardActivity.class.getName()));
    }

    @Test
    public void testBackArrowReturnsToSettingsActivity() {
        onView(withId(R.id.button4)).perform(click());
        onView(withId(R.id.imageButtonBack)).perform(click());
        onView(withId(R.id.button3)).check(matches(isDisplayed()));
    }
}
