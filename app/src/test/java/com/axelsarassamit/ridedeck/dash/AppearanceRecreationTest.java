package com.axelsarassamit.ridedeck.dash;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import static org.junit.Assert.*;

@RunWith(RobolectricTestRunner.class)
public class AppearanceRecreationTest {
    @Test public void busyWorkDefersRecreationAndIdleScreensMayRefresh(){
        assertTrue(RideAppearance.shouldDeferRecreate(true));
        assertFalse(RideAppearance.shouldDeferRecreate(false));
    }
}
