package com.axelsarassamit.ridedeck.dash;

import java.io.IOException;

final class DurationMetadata {
    private DurationMetadata() {}
    static long parseMillis(String value) throws IOException {
        if(value==null || value.trim().isEmpty()) throw new IOException("Video duration is unavailable");
        try { long duration=Long.parseLong(value.trim());if(duration<=0)throw new NumberFormatException();return duration; }
        catch(NumberFormatException invalid){throw new IOException("Video duration is invalid",invalid);}
    }
}
