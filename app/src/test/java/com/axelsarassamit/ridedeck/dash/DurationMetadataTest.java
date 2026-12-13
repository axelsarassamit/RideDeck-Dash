package com.axelsarassamit.ridedeck.dash;
import org.junit.Test;
import static org.junit.Assert.*;
public class DurationMetadataTest {
    @Test public void acceptsPositiveDuration() throws Exception {assertEquals(1234,DurationMetadata.parseMillis("1234"));}
    @Test public void rejectsMissingBlankAndNonPositiveDuration(){for(String value:new String[]{null,"","  ","0","-1","NaN"})try{DurationMetadata.parseMillis(value);fail("accepted "+value);}catch(java.io.IOException expected){}}
}
