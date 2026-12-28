package it.candy.nfclibrary.st.nfc4;

import org.junit.Test;
import static org.junit.Assert.*;

public class AccessStatusTest {
    @Test public void onlyExplicitAccessDenialIsReported() {
        assertTrue(Type4TagOperationM24SR.isInitialAccessDenied(0x69, (byte) 0x82));
        assertTrue(Type4TagOperationM24SR.isInitialAccessDenied(0x69, 0x82));
        assertFalse(Type4TagOperationM24SR.isInitialAccessDenied(0x90, 0));
        assertFalse(Type4TagOperationM24SR.isInitialAccessDenied(0x69, 0x85));
        assertFalse(Type4TagOperationM24SR.isInitialAccessDenied(0x6a, 0x82));
    }
}
