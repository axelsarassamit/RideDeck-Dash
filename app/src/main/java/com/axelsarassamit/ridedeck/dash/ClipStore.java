package com.axelsarassamit.ridedeck.dash;

import android.content.Context;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** Protected markers outlive process death. Only finalized unprotected video is recycled. */
public final class ClipStore {
    public static final long QUOTA = 2L * 1024 * 1024 * 1024;
    public static final long RESERVE = 256L * 1024 * 1024;
    private final File root;
    private final DashSettings settings;
    public ClipStore(Context context) { this(context,new DashSettings(context)); }
    ClipStore(Context context,DashSettings options) { settings = options; root = new File(context.getFilesDir(), "recordings"); root.mkdirs(); }
    public File root() { return root; }
    public static boolean protectedClip(File f) { return new File(f.getPath() + ".protected").exists(); }
    public static boolean finalized(File f) { return new File(f.getPath() + ".ready").exists(); }
    public static boolean canRecycle(File f) { return finalized(f) && !protectedClip(f); }
    public static void mark(File f, String suffix) throws IOException {
        File marker = new File(f.getPath() + suffix);
        if (!marker.exists() && !marker.createNewFile()) throw new IOException("Cannot save clip status");
    }
    public List<File> clips() {
        List<File> result = new ArrayList<>();
        File[] sessions = root.listFiles();
        if (sessions != null) for (File dir : sessions) {
            File[] files = dir.listFiles((d, n) -> n.endsWith(".mp4"));
            if (files != null) java.util.Collections.addAll(result, files);
        }
        result.sort(Comparator.comparingLong(File::lastModified).reversed());
        return result;
    }
    public synchronized void reserve(long expectedBytes) throws IOException {
        List<File> files = clips();
        // Motion sidecars are real storage too. Retained ride data must count toward
        // the user's allowance even after its video has been recycled or deleted.
        long used = usedBytes();
        for (File f : files) if(!finalized(f))used+=Math.max(0,settings.clipBytes()-f.length());
        files.sort(Comparator.comparingLong(File::lastModified));
        for (File f : files) {
            if (used + expectedBytes <= settings.quotaBytes() && root.getUsableSpace() >= settings.number("reserve",512)*1024L*1024 + expectedBytes) return;
            if (!canRecycle(f)) continue;
            long length = f.length();
            if (f.delete()) { used -= length; new File(f.getPath() + ".ready").delete(); }
        }
        if (used + expectedBytes > settings.quotaBytes() || root.getUsableSpace() < settings.number("reserve",512)*1024L*1024 + expectedBytes)
            used -= pruneSidecars(root, RecordingService.rideDirectory);
        if (used + expectedBytes > settings.quotaBytes() || root.getUsableSpace() < settings.number("reserve",512)*1024L*1024 + expectedBytes)
            throw new IOException("Storage full. Export protected clips to free space.");
    }
    static long pruneSidecars(File root, File activeRideDirectory) {
        File[] dirs=root.listFiles(File::isDirectory);if(dirs==null)return 0;
        java.util.Arrays.sort(dirs,Comparator.comparingLong(File::lastModified));long freed=0;
        for(File dir:dirs){
            if(sameDirectory(dir,activeRideDirectory))continue;
            File[] entries=dir.listFiles();if(entries==null)continue;
            boolean unsafe=false;
            for(File entry:entries)if(entry.isFile()&&entry.getName().endsWith(".mp4")&&!canRecycle(entry)){unsafe=true;break;}
            if(unsafe)continue;
            for(File entry:entries)if(entry.isFile()&&isPrunableSidecar(entry.getName())){long size=entry.length();if(entry.delete())freed+=size;}
            File[] remaining=dir.listFiles();if(remaining!=null&&remaining.length==0)dir.delete();
        }
        return freed;
    }
    private static boolean sameDirectory(File left,File right){if(right==null)return false;try{return left.getCanonicalFile().equals(right.getCanonicalFile());}catch(IOException ignored){return left.equals(right);}}
    private static boolean isPrunableSidecar(String name){return name.equals("gyro.csv")||name.equals("frames.csv")||name.equals("accel.csv")||name.matches("stabilization-.*\\.csv")||name.matches("hybrid-.*-report\\.json");}
    long usedBytes(){return bytes(root);}
    private static long bytes(File directory){long total=0;File[] entries=directory.listFiles();if(entries!=null)for(File entry:entries)total+=entry.isDirectory()?bytes(entry):entry.length();return total;}
}
