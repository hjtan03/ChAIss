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
public class CustomizeBoardActivityTest {

    @Rule
    public ActivityScenarioRule<CustomizeBoardActivity> activityRule =
            new ActivityScenarioRule<>(CustomizeBoardActivity.class);

    private SharedPreferences prefs;

    @Before
    public void clearPrefsBeforeTest() {
        prefs = ApplicationProvider
                .getApplicationContext()
                .getSharedPreferences("AppSettings", Context.MODE_PRIVATE);
        prefs.edit().clear().apply();
    }

    @Test
    public void testSelectBlueThemeAndSave() throws InterruptedException {
        onView(withId(R.id.radioThemeBlue)).perform(click());
        onView(withId(R.id.btnSaveTheme)).perform(click());

        // Give time for SharedPreferences to commit
        Thread.sleep(300);

        String theme = prefs.getString("boardTheme", "default");
        assertEquals("blue", theme);
    }

    @Test
    public void testSelectClassicThemeAndSave() throws InterruptedException {
        onView(withId(R.id.radioThemeClassic)).perform(click());
        onView(withId(R.id.btnSaveTheme)).perform(click());

        // Give time for SharedPreferences to commit
        Thread.sleep(300);

        String theme = prefs.getString("boardTheme", "default");
        assertEquals("classic", theme);
    }

    @Test
    public void testSelectGreenThemeAndSave() throws InterruptedException {
        onView(withId(R.id.radioThemeGreen)).perform(click());
        onView(withId(R.id.btnSaveTheme)).perform(click());

        // Give time for SharedPreferences to commit
        Thread.sleep(300);

        String theme = prefs.getString("boardTheme", "default");
        assertEquals("green", theme);
    }
}
