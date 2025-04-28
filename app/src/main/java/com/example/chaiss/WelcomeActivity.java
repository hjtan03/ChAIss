// Dinosaurs
package com.example.chaiss;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import androidx.appcompat.app.AppCompatActivity;

/**
 * Welcome screen that listens for a tap anywhere to move to the Main Menu.
 */
public class WelcomeActivity extends AppCompatActivity {

    // called when the WelcomeActivity is created
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_welcome);

        // set up a listener for taps anywhere on the screen
        View rootView = findViewById(android.R.id.content);
        rootView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // proceed to MainMenu when user taps the screen
                Intent intent = new Intent(WelcomeActivity.this, MainMenu.class);
                startActivity(intent);
                finish(); // close WelcomeActivity so user can't come back with back button
            }
        });
    }
}
