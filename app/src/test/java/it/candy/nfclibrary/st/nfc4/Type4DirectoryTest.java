package it.candy.nfclibrary.st.nfc4;

import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.junit.Test;
import static org.junit.Assert.*;

public class Type4DirectoryTest {
    private final byte[] directory = {
        0, 23, 32, 0, 59, 0, 52,
        4, 6, (byte) 0xE1, 4, 0, (byte) 128, 0, -1,
        4, 6, (byte) 0xE1, 9, 0, 64, 0, -1
    };

    @Test public void selectsByAdvertisedIdentifierAndPropagatesFailure() {
        List<Integer> selected = new ArrayList<>();
        stnfcTagGenHandler tag = (stnfcTagGenHandler) Proxy.newProxyInstance(
                getClass().getClassLoader(), new Class[]{stnfcTagGenHandler.class},
                (proxy, method, args) -> {
                    assertEquals("selectNdef", method.getName());
                    selected.add((Integer) args[0]);
                    return new GenErrorAppReport("", selected.size() == 1 ? 1 : 0);
                });
        stnfccchandler cc = stnfccchandler.parseDirectory(directory);
        assertNotNull(cc);
        assertTrue(cc.selectFile(tag, 1));
        assertFalse(cc.selectFile(tag, 0));
        assertFalse(cc.selectFile(tag, -1));
        assertFalse(cc.selectFile(tag, 2));
        assertEquals(Arrays.asList(0xE109, 0xE104), selected);
    }

    @Test public void rejectsTruncatedDuplicateOrInvalidFiles() {
        assertNull(stnfccchandler.parseDirectory(Arrays.copyOf(directory, 15)));
        directory[18] = 4;
        assertNull(stnfccchandler.parseDirectory(directory));
        directory[18] = 3;
        assertNull(stnfccchandler.parseDirectory(directory));
        directory[18] = 9;
        directory[16] = 5;
        assertNull(stnfccchandler.parseDirectory(directory));
    }
}
