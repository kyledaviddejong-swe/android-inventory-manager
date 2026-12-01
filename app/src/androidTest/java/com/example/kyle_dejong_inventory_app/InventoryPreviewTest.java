package com.example.kyle_dejong_inventory_app;

import android.app.Instrumentation;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;
import java.io.File;
import java.io.FileOutputStream;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.Espresso.closeSoftKeyboard;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.assertion.ViewAssertions.*;
import static androidx.test.espresso.matcher.ViewMatchers.*;
import static org.junit.Assert.*;

/** Uses disposable stock to exercise the real interface and capture portfolio previews. */
@RunWith(AndroidJUnit4.class)
public class InventoryPreviewTest {
    private Context context;
    private InventoryDatabaseHelper helper;
    private ActivityScenario<InventoryActivity> scenario;
    private long userId;

    @Before public void setUp() {
        context = InstrumentationRegistry.getInstrumentation().getTargetContext();
        context.deleteDatabase("warehouse_inventory.db");
        helper = new InventoryDatabaseHelper(context);
        userId = helper.createUser("portfolio-demo", "disposable demo password");
        helper.addInventoryItem("Bolts", 12, "A1");
        helper.addInventoryItem("Cable ties", 45, "A2");
        helper.addInventoryItem("Nuts", 24, "B1");
        helper.addInventoryItem("Packing tape", 0, "B2");
        helper.addInventoryItem("Screws", 36, "C1");
        helper.addInventoryItem("Washers", 0, "C2");
        scenario = ActivityScenario.launch(new Intent(context, InventoryActivity.class)
                .putExtra("USER_ID", userId));
    }

    @After public void tearDown() {
        if (scenario != null) scenario.close();
        helper.close();
        context.deleteDatabase("warehouse_inventory.db");
    }

    @Test public void inventoryEditingAndZeroStockPreviews() throws Exception {
        closeSoftKeyboard();
        onView(withText("Bolts")).check(matches(isDisplayed()));
        capture("inventory.png");

        onView(withText("Bolts")).perform(click());
        onView(withId(R.id.editQuantity)).check(matches(withText("12")));
        closeSoftKeyboard();
        capture("edit-item.png");
        onView(withId(R.id.buttonCancelItem)).perform(click());

        onView(withId(R.id.buttonZeroStock)).perform(click());
        onView(withText("Bolts")).check(doesNotExist());
        onView(withText("Washers")).check(matches(isDisplayed()));
        scenario.recreate();
        closeSoftKeyboard();
        onView(withText("Bolts")).check(doesNotExist());
        onView(withText("Washers")).check(matches(isDisplayed()));
        capture("zero-stock.png");
    }

    private void capture(String name) throws Exception {
        Instrumentation instrumentation = InstrumentationRegistry.getInstrumentation();
        instrumentation.waitForIdleSync();
        instrumentation.getUiAutomation().waitForIdle(500, 5000);
        Bitmap screenshot = instrumentation.getUiAutomation().takeScreenshot();
        assertNotNull("The emulator must provide a screenshot", screenshot);
        File directory = new File(context.getExternalFilesDir(null), "screenshots");
        assertTrue(directory.isDirectory() || directory.mkdirs());
        try (FileOutputStream output = new FileOutputStream(new File(directory, name))) {
            assertTrue(screenshot.compress(Bitmap.CompressFormat.PNG, 100, output));
        } finally {
            screenshot.recycle();
        }
    }
}
