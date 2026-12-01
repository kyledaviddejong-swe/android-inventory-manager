package com.example.kyle_dejong_inventory_app;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import androidx.recyclerview.widget.RecyclerView;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.android.controller.ActivityController;
import static org.junit.Assert.*;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34)
public class InventoryActivityTest {
    private Context context;
    private InventoryDatabaseHelper helper;
    private long userId;
    private ActivityController<InventoryActivity> controller;

    @Before public void setUp() {
        context = RuntimeEnvironment.getApplication();
        context.deleteDatabase("warehouse_inventory.db");
        helper = new InventoryDatabaseHelper(context);
        userId = helper.createUser("demo-user", "demo password");
        helper.addInventoryItem("Bolts", 12, "A1");
        helper.addInventoryItem("Bolts", 0, "B2");
        helper.addInventoryItem("Washers", 0, "C3");
    }

    private ActivityController<InventoryActivity> createController() {
        return Robolectric.buildActivity(InventoryActivity.class,
                new Intent(context, InventoryActivity.class).putExtra("USER_ID", userId));
    }

    private int visibleItemCount() {
        RecyclerView inventory = controller.get().findViewById(R.id.recyclerInventory);
        return inventory.getAdapter().getItemCount();
    }

    @After public void tearDown() {
        if (controller != null) controller.pause().stop().destroy();
        helper.close();
        context.deleteDatabase("warehouse_inventory.db");
    }

    @Test public void zeroStockFilterAndSearchSurviveRecreation() {
        controller = createController().setup();
        assertEquals(3, visibleItemCount());
        ((EditText) controller.get().findViewById(R.id.editSearch)).setText("Bolts");
        assertEquals(2, visibleItemCount());
        controller.get().findViewById(R.id.buttonZeroStock).performClick();
        assertEquals(1, visibleItemCount());

        Bundle state = new Bundle();
        controller.saveInstanceState(state).pause().stop().destroy();
        controller = createController().create(state).start().restoreInstanceState(state).resume().visible();

        assertEquals("Bolts", ((EditText) controller.get().findViewById(R.id.editSearch)).getText().toString());
        assertEquals(1, visibleItemCount());
        Button filter = controller.get().findViewById(R.id.buttonZeroStock);
        assertEquals(context.getString(R.string.show_all_items), filter.getText().toString());
        filter.performClick();
        assertEquals(2, visibleItemCount());
    }
}
