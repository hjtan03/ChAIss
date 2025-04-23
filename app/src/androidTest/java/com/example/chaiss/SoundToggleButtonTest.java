package com.example.chaiss;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static org.junit.Assert.assertEquals;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.rules.ActivityScenarioRule;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

@RunWith(AndroidJUnit4.class)
public class SoundToggleButtonTest {

    @Rule
    public ActivityScenarioRule<SettingsActivity> activityRule =
            new ActivityScenarioRule<>(SettingsActivity.class);

    private SharedPreferences prefs;

    @Before
    public void setupPrefs() {
        prefs = ApplicationProvider.getApplicationContext()
                .getSharedPreferences("AppSettings", Context.MODE_PRIVATE);
        prefs.edit().putBoolean("soundEnabled", true).apply(); // Start with ON
    }

    @Test
    public void testSoundButtonTogglesOffThenOn() {
        // Toggle OFF
        onView(withId(R.id.button3)).perform(click());
        boolean isSoundOn = prefs.getBoolean("soundEnabled", true);
        assertEquals(false, isSoundOn);

        // Toggle ON
        onView(withId(R.id.button3)).perform(click());
        isSoundOn = prefs.getBoolean("soundEnabled", false);
        assertEquals(true, isSoundOn);
    }
}
