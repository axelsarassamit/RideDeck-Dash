package com.axelsarassamit.ridedeck.dash;

/** Runs best-effort camera shutdown in surface-safe order, even when a step fails. */
final class CameraResourceTeardown {
    static void close(Runnable stopRecorder, Runnable stopRepeating, Runnable abortCaptures,
                      Runnable closeSession, Runnable releaseRecorder, Runnable closeCamera, Runnable closeView) {
        run(stopRecorder); run(stopRepeating); run(abortCaptures); run(closeSession);
        run(releaseRecorder); run(closeCamera); run(closeView);
    }
    private static void run(Runnable action) { if(action!=null)try{action.run();}catch(RuntimeException ignored){} }
    private CameraResourceTeardown() { }
}
