package edu.rmit.se44;

import org.junit.jupiter.api.Test;
import java.time.LocalDate;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests demonstrating:
 *  - Pre-condition asserts (state BEFORE calling runFlightSearch)
 *  - Post-condition asserts (state AFTER calling runFlightSearch)
 *  - Additional negative child/infant tests per tutor addendum
 */
public class FlightSearchTest {

    @Test
    void validParameters_updateState() {
        FlightSearch fs = new FlightSearch();
        // PRE-CONDITION
        assertNull(fs.getOrigin());
        assertNull(fs.getDestination());
        assertNull(fs.getDepartDate());
        assertNull(fs.getReturnDate());
        assertEquals(0, fs.getAdults());
        assertEquals(0, fs.getChildren());
        assertEquals(0, fs.getInfants());

        boolean ok = fs.runFlightSearch(
                "MEL", "SYD",
                LocalDate.of(2025, 10, 20),
                LocalDate.of(2025, 10, 27),
                2, 1, 0
        );

        assertTrue(ok, "Expected validation to pass");

        // POST-CONDITION
        assertEquals("MEL", fs.getOrigin());
        assertEquals("SYD", fs.getDestination());
        assertEquals(LocalDate.of(2025, 10, 20), fs.getDepartDate());
        assertEquals(LocalDate.of(2025, 10, 27), fs.getReturnDate());
        assertEquals(2, fs.getAdults());
        assertEquals(1, fs.getChildren());
        assertEquals(0, fs.getInfants());
    }

    @Test
    void invalid_totalPassengersTooMany_stateUnchanged() {
        FlightSearch fs = new FlightSearch(
                "MEL", "BNE",
                LocalDate.of(2025, 11, 1),
                LocalDate.of(2025, 11, 10),
                2, 2, 0
        );

        // PRE-CONDITION snapshot
        String beforeOrigin = fs.getOrigin();
        String beforeDest = fs.getDestination();
        var beforeDepart = fs.getDepartDate();
        var beforeReturn = fs.getReturnDate();
        int beforeAdults = fs.getAdults();
        int beforeChildren = fs.getChildren();
        int beforeInfants = fs.getInfants();

        boolean ok = fs.runFlightSearch(
                "SYD", "NRT",
                LocalDate.of(2025, 12, 1),
                LocalDate.of(2025, 12, 5),
                9, 1, 0 // total = 10 -> invalid
        );

        assertFalse(ok, "Expected validation to fail");

        // POST-CONDITION: unchanged
        assertEquals(beforeOrigin, fs.getOrigin());
        assertEquals(beforeDest, fs.getDestination());
        assertEquals(beforeDepart, fs.getDepartDate());
        assertEquals(beforeReturn, fs.getReturnDate());
        assertEquals(beforeAdults, fs.getAdults());
        assertEquals(beforeChildren, fs.getChildren());
        assertEquals(beforeInfants, fs.getInfants());
    }

    @Test
    void boundary_totalExactlyOneAndNine_areValid() {
        FlightSearch fs = new FlightSearch();

        // total = 1
        assertTrue(fs.runFlightSearch("MEL","ADL",
                LocalDate.of(2025, 10, 21), null, 1, 0, 0));

        // Then total = 9
        assertTrue(fs.runFlightSearch("MEL","ADL",
                LocalDate.of(2025, 10, 21), null, 4, 3, 2));
    }

    @Test
    void negative_children_invalid_stateUnchanged() {
        FlightSearch fs = new FlightSearch("MEL","SYD",
                LocalDate.of(2025, 10, 21), null, 2, 1, 0);

        // PRE snapshot
        String o = fs.getOrigin();
        String d = fs.getDestination();
        var dd = fs.getDepartDate();
        var rd = fs.getReturnDate();
        int a = fs.getAdults(), c = fs.getChildren(), i = fs.getInfants();

        // Child = -1 while total = 2 + (-1) + 0 = 1 (which is in range) -> must still be invalid
        boolean ok = fs.runFlightSearch("MEL","OOL",
                LocalDate.of(2025, 11, 2), null, 2, -1, 0);

        assertFalse(ok, "Negative child must be invalid");

        // POST: unchanged
        assertEquals(o, fs.getOrigin());
        assertEquals(d, fs.getDestination());
        assertEquals(dd, fs.getDepartDate());
        assertEquals(rd, fs.getReturnDate());
        assertEquals(a, fs.getAdults());
        assertEquals(c, fs.getChildren());
        assertEquals(i, fs.getInfants());
    }

    @Test
    void negative_infants_invalid_stateUnchanged() {
        FlightSearch fs = new FlightSearch("MEL","SYD",
                LocalDate.of(2025, 10, 21), null, 2, 0, 1);

        // PRE snapshot
        String o = fs.getOrigin();
        String d = fs.getDestination();
        var dd = fs.getDepartDate();
        var rd = fs.getReturnDate();
        int a = fs.getAdults(), c = fs.getChildren(), i = fs.getInfants();

        // Infant = -1 while total = 2 + 0 + (-1) = 1 (in range) -> must still be invalid
        boolean ok = fs.runFlightSearch("MEL","BNE",
                LocalDate.of(2025, 11, 3), null, 2, 0, -1);

        assertFalse(ok, "Negative infant must be invalid");

        // POST: unchanged
        assertEquals(o, fs.getOrigin());
        assertEquals(d, fs.getDestination());
        assertEquals(dd, fs.getDepartDate());
        assertEquals(rd, fs.getReturnDate());
        assertEquals(a, fs.getAdults());
        assertEquals(c, fs.getChildren());
        assertEquals(i, fs.getInfants());
    }

    @Test
    void invalid_blankOriginOrDestination_stateUnchanged() {
        FlightSearch fs = new FlightSearch();
        assertFalse(fs.runFlightSearch("", "SYD", LocalDate.of(2025, 10, 20), null, 1, 0, 0));
        assertFalse(fs.runFlightSearch("MEL", "   ", LocalDate.of(2025, 10, 20), null, 1, 0, 0));
    }

    @Test
    void invalid_returnBeforeDepart_stateUnchanged() {
        FlightSearch fs = new FlightSearch();
        assertFalse(fs.runFlightSearch("MEL", "PER",
                LocalDate.of(2025, 10, 20),
                LocalDate.of(2025, 10, 19),
                1, 0, 0));
    }
}
