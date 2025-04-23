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

    @Before
    public void clearPrefsBeforeTest() {
        SharedPreferences prefs = ApplicationProvider
                .getApplicationContext()
                .getSharedPreferences("AppSettings", Context.MODE_PRIVATE);
        prefs.edit().clear().apply();
    }

    @Test
    public void testSelectBlueThemeAndSave() {
        // Tap the blue theme radio button
        onView(withId(R.id.radioThemeBlue)).perform(click());

        // Tap the save button
        onView(withId(R.id.btnSaveTheme)).perform(click());

        // Check that the shared preference has been updated
        SharedPreferences prefs = ApplicationProvider
                .getApplicationContext()
                .getSharedPreferences("AppSettings", Context.MODE_PRIVATE);
        String theme = prefs.getString("boardTheme", "default");
        assertEquals("blue", theme);


    }
    @Test
    public void testSelectClassicThemeAndSave() {
        // Tap the classic theme radio button
        onView(withId(R.id.radioThemeClassic)).perform(click());

        // Tap the save button
        onView(withId(R.id.btnSaveTheme)).perform(click());

        // Check shared preference
        SharedPreferences prefs = ApplicationProvider
                .getApplicationContext()
                .getSharedPreferences("AppSettings", Context.MODE_PRIVATE);
        String theme = prefs.getString("boardTheme", "default");
        assertEquals("classic", theme);
    }
    @Test
    public void testSelectGreenThemeAndSave() {
        // Tap the green theme radio button
        onView(withId(R.id.radioThemeGreen)).perform(click());

        // Tap the save button
        onView(withId(R.id.btnSaveTheme)).perform(click());

        // Check shared preference
        SharedPreferences prefs = ApplicationProvider
                .getApplicationContext()
                .getSharedPreferences("AppSettings", Context.MODE_PRIVATE);
        String theme = prefs.getString("boardTheme", "default");
        assertEquals("green", theme);
    }

}
