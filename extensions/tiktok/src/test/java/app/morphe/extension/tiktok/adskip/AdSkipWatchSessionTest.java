package app.morphe.extension.tiktok.adskip;

import org.junit.Test;

import static org.junit.Assert.*;

public class AdSkipWatchSessionTest {
    @Test public void watchAppliesToChosenOccurrenceOnlyOnCurrentVisit() {
        Object player = new Object();
        AdSkipWatchSession a = new AdSkipWatchSession("a", player);
        assertTrue(a.replay(a, 4, 1000, 4000, () -> {
            assertTrue(a.allows(4, 1000, 4000)); // Even in a synchronous seek callback.
            return true;
        }));
        assertSame(a, a.visit("a", player));
        assertTrue(a.allows(4, 1050, 4010));
        assertFalse(a.allows(4, 7000, 9000));
        assertFalse(a.allows(5, 1000, 4000));
    }

    @Test public void quickSwipeAwayAndBackCannotCarryExceptionOrAcceptOldNotice() {
        Object player = new Object();
        AdSkipWatchSession a = new AdSkipWatchSession("a", player);
        assertTrue(a.replay(a, 4, 1000, 4000, () -> true));
        AdSkipWatchSession b = a.visit("b", player);
        AdSkipWatchSession back = b.visit("a", player);
        assertNotSame(a, back);
        for (AdSkipWatchSession current : new AdSkipWatchSession[]{b, back, a.visit("a", new Object())}) {
            assertFalse(current.allows(4, 1000, 4000));
            assertFalse(current.replay(a, 4, 1000, 4000, () -> {
                fail("An expired notice must not seek the active player");
                return true;
            }));
            assertFalse(current.allows(4, 1000, 4000));
        }
    }

    @Test public void failedSeekDoesNotSuppressSkipping() {
        Object player = new Object();
        AdSkipWatchSession a = new AdSkipWatchSession("a", player);
        assertFalse(a.replay(a, 4, 1000, 4000, () -> false));
        assertFalse(a.allows(4, 1000, 4000));
    }
}
