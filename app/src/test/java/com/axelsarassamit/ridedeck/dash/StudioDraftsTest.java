package com.axelsarassamit.ridedeck.dash;

import android.content.Context;
import android.os.Bundle;
import android.os.Parcel;
import androidx.test.core.app.ApplicationProvider;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import java.io.FileOutputStream;
import java.nio.file.Files;
import java.util.ArrayList;
import static org.junit.Assert.*;

@RunWith(RobolectricTestRunner.class)
public class StudioDraftsTest {
    private final Context context=ApplicationProvider.getApplicationContext();
    @Test public void writesUtf8JsonAndReadsProjectArraysAndRecipeValues()throws Exception{
        Bundle project=new Bundle();ArrayList<String> paths=new ArrayList<>();paths.add("/private/ride/rear-0001.mp4");project.putStringArrayList("paths",paths);project.putLongArray("starts",new long[]{1200});project.putLongArray("ends",new long[]{6400});project.putBoolean("pip",true);
        Bundle recipe=new Bundle();recipe.putInt("studio_stabilize",2);recipe.putString("studio_music","content://example/music");
        StudioDrafts.save(context,"sample-draft",project,recipe);
        byte[] bytes=Files.readAllBytes(StudioDrafts.file(context,"sample-draft").toPath());assertEquals('{',bytes[0]);
        Bundle restored=StudioDrafts.read(context,"sample-draft");Bundle restoredProject=restored.getBundle("project"),restoredRecipe=restored.getBundle("recipe");
        assertEquals(paths,restoredProject.getStringArrayList("paths"));assertArrayEquals(new long[]{1200},restoredProject.getLongArray("starts"));assertTrue(restoredProject.getBoolean("pip"));
        assertEquals(2,restoredRecipe.getInt("studio_stabilize"));assertEquals("content://example/music",restoredRecipe.getString("studio_music"));
    }

    @Test public void readsLegacyParcelAsReadOnlyFallback()throws Exception{
        Bundle legacy=new Bundle();legacy.putInt("schema",1);legacy.putBundle("project",new Bundle());legacy.putBundle("recipe",new Bundle());
        Parcel parcel=Parcel.obtain();byte[] bytes;try{parcel.writeBundle(legacy);bytes=parcel.marshall();}finally{parcel.recycle();}
        try(FileOutputStream out=new FileOutputStream(StudioDrafts.file(context,"legacy-draft"))){out.write(bytes);}
        assertEquals(2,StudioDrafts.read(context,"legacy-draft").getInt("schema"));
    }
}
