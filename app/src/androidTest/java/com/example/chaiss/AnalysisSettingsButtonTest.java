package com.example.chaiss;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.intent.Intents.intended;
import static androidx.test.espresso.intent.matcher.IntentMatchers.hasComponent;

import androidx.test.ext.junit.rules.ActivityScenarioRule;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.espresso.intent.Intents;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

@RunWith(AndroidJUnit4.class)
public class AnalysisSettingsButtonTest {

    @Rule
    public ActivityScenarioRule<AnalysisActivity> activityRule =
            new ActivityScenarioRule<>(AnalysisActivity.class);

    @Before
    public void setup() {
        Intents.init();
    }

    @Test
    public void clickSettingsButton_startsSettingsActivity() {
        onView(withId(R.id.imageButton2))
                .perform(click());

        intended(hasComponent(SettingsActivity.class.getName()));
    }
}

