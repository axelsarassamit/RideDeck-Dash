package com.axelsarassamit.ridedeck.dash;
import org.junit.Test;
import java.util.*;
import static org.junit.Assert.*;
public class CameraResourceTeardownTest {
    @Test public void releasesRecorderSurfaceOnlyAfterSessionShutdown(){
        List<String> order=new ArrayList<>();
        CameraResourceTeardown.close(()->order.add("stop"),()->order.add("repeat"),()->order.add("abort"),()->order.add("session"),()->order.add("release"),()->order.add("camera"),()->order.add("view"));
        assertEquals(Arrays.asList("stop","repeat","abort","session","release","camera","view"),order);
    }
    @Test public void continuesCleanupWhenOneCloseStepThrows(){
        List<String> order=new ArrayList<>();
        CameraResourceTeardown.close(()->order.add("stop"),()->{throw new IllegalStateException();},()->order.add("abort"),()->order.add("session"),()->order.add("release"),()->order.add("camera"),()->order.add("view"));
        assertEquals(Arrays.asList("stop","abort","session","release","camera","view"),order);
    }
}
