package org.love2d.android;

import android.app.Activity;
import android.os.Bundle;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup.LayoutParams;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityNodeInfo;
import android.view.accessibility.AccessibilityNodeInfo.AccessibilityAction;
import android.widget.LinearLayout;

import org.libsdl.app.SDLActivity;

// turns TalkBack's one-finger gestures into key presses
//   by creating invisible views that the gestures navigate between
// (none of these views are clickable, so touch and hover events fall through to the game)
public class SwipeTrap {
	public static void attach(Activity activity) {
		View left = new View(activity);
		View center = new View(activity);
		View right = new View(activity);

		// load app name for use on the main control element
		CharSequence appName = activity.getApplicationInfo().loadLabel(activity.getPackageManager());

		left.setContentDescription("Left");
		center.setContentDescription(appName);
		right.setContentDescription("Right");

		// if these views get focus, press the matching key (left or right)
		left.setAccessibilityDelegate(side(center, KeyEvent.KEYCODE_DPAD_LEFT));
		right.setAccessibilityDelegate(side(center, KeyEvent.KEYCODE_DPAD_RIGHT));
		center.setAccessibilityDelegate(center(left, right));

		// TalkBack has to find the center view first, so hide the side boxes
		showToTalkBack(left, false);
		showToTalkBack(right, false);

		// cover the screen with the center panel, and include thin strips on the left and right
		int sideBoxWidth = 8;
		int remainingWidthWeight = 1;
		LinearLayout boxes = new LinearLayout(activity);
		boxes.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);
		boxes.addView(left, new LinearLayout.LayoutParams(sideBoxWidth, LayoutParams.MATCH_PARENT));
		boxes.addView(center, new LinearLayout.LayoutParams(0, LayoutParams.MATCH_PARENT, remainingWidthWeight));
		boxes.addView(right, new LinearLayout.LayoutParams(sideBoxWidth, LayoutParams.MATCH_PARENT));
		activity.addContentView(boxes, new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT));
	}

	static View.AccessibilityDelegate side(View center, int key) {
		return new View.AccessibilityDelegate() {
			@Override public boolean performAccessibilityAction(View view, int action, Bundle args) {
				// only process focus interactions
				if (action != AccessibilityNodeInfo.ACTION_ACCESSIBILITY_FOCUS) return false;

				// it's only a swipe if it came from the center
				// (otherwise hide this view so we re-target the center)
				if (!center.isAccessibilityFocused()) {
					showToTalkBack(view, false);
					return false;
				}

				// press the key, but don't take focus, so it stays in the center "trap"
				return press(key);
			}

			// do not register an event when a user is "exploring by touch" in this area
			@Override public void sendAccessibilityEvent(View view, int event) {}
		};
	}

	static View.AccessibilityDelegate center(View left, View right) {
		return new View.AccessibilityDelegate() {
			@Override public void onInitializeAccessibilityNodeInfo(View view, AccessibilityNodeInfo info) {
				super.onInitializeAccessibilityNodeInfo(view, info);
				// TalkBack turns swiping up and down on a SeekBar into scroll actions
				info.setClassName("android.widget.SeekBar");
				info.addAction(AccessibilityAction.ACTION_CLICK);
				info.addAction(AccessibilityAction.ACTION_SCROLL_FORWARD);
				info.addAction(AccessibilityAction.ACTION_SCROLL_BACKWARD);
			}

			@Override public boolean performAccessibilityAction(View view, int action, Bundle args) {
				switch (action) {
					case AccessibilityNodeInfo.ACTION_SCROLL_FORWARD: return press(KeyEvent.KEYCODE_DPAD_UP);
					case AccessibilityNodeInfo.ACTION_SCROLL_BACKWARD: return press(KeyEvent.KEYCODE_DPAD_DOWN);
					case AccessibilityNodeInfo.ACTION_CLICK: return press(KeyEvent.KEYCODE_ENTER);

					// only show the side boxes while the center has the focus
					case AccessibilityNodeInfo.ACTION_ACCESSIBILITY_FOCUS:
						showToTalkBack(left, true);
						showToTalkBack(right, true);
						break;
					case AccessibilityNodeInfo.ACTION_CLEAR_ACCESSIBILITY_FOCUS:
						showToTalkBack(left, false);
						showToTalkBack(right, false);
						break;
				}

				return super.performAccessibilityAction(view, action, args);
			}

			@Override public void sendAccessibilityEvent(View view, int event) {
				// don't announce the box every time the screen is touched
				if (event == AccessibilityEvent.TYPE_VIEW_HOVER_ENTER && view.isAccessibilityFocused()) return;
				super.sendAccessibilityEvent(view, event);
			}
		};
	}

	static void showToTalkBack(View box, boolean show) {
		box.setImportantForAccessibility(show ? View.IMPORTANT_FOR_ACCESSIBILITY_YES : View.IMPORTANT_FOR_ACCESSIBILITY_NO);
	}

	// SDL queues these for the game, which acts on the key release
	static boolean press(int key) {
		SDLActivity.onNativeKeyDown(key);
		SDLActivity.onNativeKeyUp(key);
		return true;
	}
}
