package com.example.chaiss;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;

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
        onView(withId(R.id.info_button)).perform(click());

        onView(withText("The analysis feature allows users to set up their board however they want. The \"X's\" represent non-pawn pieces still in their original row. This promotes piece development.\n" +
                "\n" +
                "Drag any piece you want to move to any open square to move it. If you want to remove a piece, simply drag any piece on top of it, or you can use our \"Delete Piece\" button. \n" +
                "\n" +
                "If you mistakenly removed a piece, you may add a piece back through the \"Add Piece\" button. If you want to start over, simply press the \"Reset Board\" Button.\n" +
                "\n" +
                "Our analysis feature gives the current score evaluation of the given game by scoring the pieces of both sides. If you analyze with \"White to Move\", a positive number is better for the white position, while a negative number is better for black. If you analyze with \"Black to Move\", a positive number is better for the black position, while a negative number is better for white.  Pawns are worth 1, Knights/Bishops are worth 3, Rooks are worth 5, and Queens are worth 9.\n" +
                "\n" +
                "For the pawn structure score, it looks at two common weaknesses: Two pawns stacked on the same file, or any pawn with no friendly pawns on adjacent files. These weaknesses will hurt your position, and modify the score in increments of 0.5. A positive number is better for the analyzing position, while a negative number is better for opposing side. 0 indicates a balanced pawn structure.\n" +
                "\n" +
                "For the piece development score, it evaluates how many of each side’s knights and bishops have moved off the back rank into more active squares. These developed pieces are crucial for controlling space and will modify the score in increments of 1. The score is the difference between the number of developed white pieces and developed black pieces. A positive number is better for the analyzing position, while a negative number is better for opposing side. 0 indicates a balanced pawn structure.\n" +
                "\n" +
                "For the king safety score, the engine evaluates how well each king is protected. A king is considered safer when it remains on the back rank, and slightly penalized if it has moved forward. The function also checks whether there are pawns in front of the king by examining the three squares directly in front of it: front-left, front-center, and front-right. For each friendly pawn in those squares, the king earns +0.5 points, reflecting a stronger protective shield. A positive number is better for the analyzing position, while a negative number is better for opposing side. A score of 0 indicates that both kings are equally protected.\n" +
                "\n" +
                "Once you analyze the position, we also provide the next best move based on the all of our data, and who's turn it is to move.\n")) // 🔁 Replace with your actual dialog title/message text
                .check(matches(isDisplayed()));
    }
}
