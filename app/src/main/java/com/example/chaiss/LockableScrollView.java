package com.example.chaiss;

import android.content.Context;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.widget.ScrollView;

/**
 * A custom ScrollView that allows enabling or disabling scrolling behavior.
 */
public class LockableScrollView extends ScrollView {

    private boolean isScrollingEnabled = true; // tracks whether scrolling is allowed

    // constructor for creating view programmatically
    public LockableScrollView(Context context) {
        super(context);
    }

    // constructor for inflating view from XML
    public LockableScrollView(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    /**
     * Enable or disable scrolling.
     * @param enabled true to allow scrolling, false to disable scrolling
     */
    public void setScrollingEnabled(boolean enabled) {
        isScrollingEnabled = enabled;
    }

    /**
     * Determines whether to intercept touch events based on scrolling state.
     * @param ev the motion event
     * @return true if scrolling is enabled and the event should be intercepted
     */
    @Override
    public boolean onInterceptTouchEvent(MotionEvent ev) {
        return isScrollingEnabled && super.onInterceptTouchEvent(ev);
    }

    /**
     * Handles touch events based on scrolling state.
     * @param ev the motion event
     * @return true if scrolling is enabled and the event is handled
     */
    @Override
    public boolean onTouchEvent(MotionEvent ev) {
        return isScrollingEnabled && super.onTouchEvent(ev);
    }
}