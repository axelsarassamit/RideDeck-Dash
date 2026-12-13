package com.axelsarassamit.ridedeck.dash;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;
import java.io.File;
import static org.junit.Assert.*;

public class ClipStoreTest {
    @Rule public TemporaryFolder files = new TemporaryFolder();
    @Test public void incompleteAndProtectedFilesSurviveRecycling() throws Exception {
        File clip = files.newFile("rear-0001.mp4");
        assertFalse(ClipStore.canRecycle(clip));
        ClipStore.mark(clip, ".ready");
        assertTrue(ClipStore.canRecycle(clip));
        ClipStore.mark(clip, ".protected");
        File reopenedAfterProcessDeath = new File(clip.getPath());
        assertTrue(ClipStore.finalized(reopenedAfterProcessDeath));
        assertTrue(ClipStore.protectedClip(reopenedAfterProcessDeath));
        assertFalse(ClipStore.canRecycle(reopenedAfterProcessDeath));
    }
    @Test public void protectionDoesNotMarkInterruptedFootageAsComplete() throws Exception {
        File clip = files.newFile("front-0001.mp4");
        ClipStore.mark(clip, ".protected");
        ClipStore.mark(clip, ".protected");
        assertFalse(ClipStore.finalized(clip));
        assertFalse(ClipStore.canRecycle(clip));
    }
    @Test public void prunesOnlyOldUnprotectedSidecarsAndKeepsActiveOrUnfinishedRideFolders() throws Exception {
        File root=files.newFolder("recordings");
        File old=files.newFolder("recordings","old");File oldSidecar=new File(old,"gyro.csv");java.nio.file.Files.write(oldSidecar.toPath(),new byte[64]);
        File active=files.newFolder("recordings","active");File activeSidecar=new File(active,"frames.csv");java.nio.file.Files.write(activeSidecar.toPath(),new byte[32]);
        File unfinished=files.newFolder("recordings","unfinished");File partial=new File(unfinished,"rear-0001.mp4");java.nio.file.Files.write(partial.toPath(),new byte[16]);File protectedSidecar=new File(unfinished,"accel.csv");java.nio.file.Files.write(protectedSidecar.toPath(),new byte[16]);
        old.setLastModified(1);active.setLastModified(2);unfinished.setLastModified(3);
        assertEquals(64,ClipStore.pruneSidecars(root,active));
        assertFalse(oldSidecar.exists());assertTrue(activeSidecar.exists());assertTrue(protectedSidecar.exists());assertTrue(partial.exists());
    }
}
