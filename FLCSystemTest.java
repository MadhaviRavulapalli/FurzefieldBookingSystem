import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.ArrayList;

public class FLCSystemTest {

    private FLCSystem system;

    @Before
    public void setUp() {
        Session.resetIdCounter();
        Booking.resetIdCounter();
        system = new FLCSystem();
        system.registerParticipant("T001", "Alice");
        system.registerParticipant("T002", "Bob");
        system.registerParticipant("T003", "Clara");
        system.registerParticipant("T004", "David");
        system.registerParticipant("T005", "Emma");
    }

    // ---- Registration ----

    @Test
    public void testRegister_success() {
        assertTrue(system.registerParticipant("T099", "New User"));
        assertNotNull(system.getParticipant("T099"));
    }

    @Test
    public void testRegister_duplicateId_fails() {
        assertFalse(system.registerParticipant("T001", "Duplicate"));
    }

    @Test
    public void testRegister_emptyId_fails() {
        assertFalse(system.registerParticipant("", "No ID"));
    }

    @Test
    public void testRegister_nullName_fails() {
        assertFalse(system.registerParticipant("T099", null));
    }

    // ---- Booking ----

    @Test
    public void testBookSession_success() {
        Booking b = system.bookSession("T001", 1);
        assertNotNull(b);
        assertEquals(BookingStatus.BOOKED, b.getStatus());
    }

    @Test
    public void testBookSession_sessionFull_rejected() {
        system.bookSession("T001", 1);
        system.bookSession("T002", 1);
        system.bookSession("T003", 1);
        system.bookSession("T004", 1);
        Booking b = system.bookSession("T005", 1);
        assertNull("5th booking into 4-capacity session must fail", b);
    }

    @Test
    public void testBookSession_duplicateBooking_rejected() {
        system.bookSession("T001", 1);
        Booking dup = system.bookSession("T001", 1);
        assertNull("Duplicate booking must be rejected", dup);
    }

    @Test
    public void testBookSession_unknownParticipant_fails() {
        assertNull(system.bookSession("UNKNOWN", 1));
    }

    @Test
    public void testBookSession_unknownSession_fails() {
        assertNull(system.bookSession("T001", 9999));
    }

    // ---- Cancel ----

    @Test
    public void testCancelBooking_success() {
        Booking b = system.bookSession("T001", 1);
        assertTrue(system.cancelBooking(b.getBookingId()));
        assertEquals(BookingStatus.CANCELLED, b.getStatus());
    }

    @Test
    public void testCancelBooking_freesSpace() {
        system.bookSession("T001", 2);
        system.bookSession("T002", 2);
        system.bookSession("T003", 2);
        Booking b4 = system.bookSession("T004", 2);
        assertTrue(system.getSchedule().findSessionById(2).isFull());

        system.cancelBooking(b4.getBookingId());
        assertFalse(system.getSchedule().findSessionById(2).isFull());
    }

    @Test
    public void testCancelBooking_nonExistent_fails() {
        assertFalse(system.cancelBooking(9999));
    }

    // ---- Change ----

    @Test
    public void testChangeBooking_success() {
        Booking b = system.bookSession("T001", 1);
        int id = b.getBookingId();
        assertTrue(system.changeBooking(id, 2));

        assertEquals("Booking ID must stay the same", id, b.getBookingId());
        assertEquals(BookingStatus.CHANGED, b.getStatus());
        assertEquals(2, b.getSession().getSessionId());
    }

    @Test
    public void testChangeBooking_targetFull_fails() {
        system.bookSession("T001", 3);
        system.bookSession("T002", 3);
        system.bookSession("T003", 3);
        system.bookSession("T004", 3);

        Booking b = system.bookSession("T001", 1); // T001 now in session 1
        // try to move T001 to full session 3
        assertFalse(system.changeBooking(b.getBookingId(), 3));
        // still in session 1
        assertEquals(1, b.getSession().getSessionId());
    }

    // ---- Attend ----

    @Test
    public void testAttendLesson_success() {
        Booking b = system.bookSession("T001", 1);
        assertTrue(system.attendLesson(b.getBookingId(), "Great class!", 5));
        assertEquals(BookingStatus.ATTENDED, b.getStatus());
        assertEquals("Great class!", b.getReviewText());
        assertEquals(5, b.getRating());
    }

    @Test
    public void testAttendLesson_invalidRating_fails() {
        Booking b = system.bookSession("T001", 1);
        assertFalse(system.attendLesson(b.getBookingId(), "ok", 6));
        assertFalse(system.attendLesson(b.getBookingId(), "ok", 0));
    }

    @Test
    public void testAttendLesson_recordsRatingInSession() {
        Booking b1 = system.bookSession("T001", 1);
        Booking b2 = system.bookSession("T002", 1);
        system.attendLesson(b1.getBookingId(), "Loved it", 4);
        system.attendLesson(b2.getBookingId(), "Good", 2);
        Session s = system.getSchedule().findSessionById(1);
        // Two ratings: 4 and 2 -> average = 3.0
        assertEquals("Average rating should be mean of submitted scores",
            3.0, s.getAverageRating(), 0.001);
    }

    // ---- Schedule ----

    @Test
    public void testSchedule_has48Sessions() {
        assertEquals(48, system.getSchedule().getTotalSessions());
    }

    @Test
    public void testSchedule_eachWeekendHas6Sessions() {
        for (int w = 1; w <= 8; w++)
            assertEquals("Weekend " + w, 6, system.getSchedule().getSessionsForWeekend(w).size());
    }

    @Test
    public void testSchedule_atLeastFourExerciseTypes() {
        ArrayList<String> types = new ArrayList<>();
        for (Session s : system.getSchedule().getAllSessions()) {
            if (!types.contains(s.getExerciseType().getName()))
                types.add(s.getExerciseType().getName());
        }
        assertTrue(types.size() >= 4);
    }

    @Test
    public void testSchedule_findById_session1_isWeekend1SatMorning() {
        Session s = system.getSchedule().findSessionById(1);
        assertNotNull(s);
        assertEquals(1, s.getWeekendNumber());
        assertEquals(DayType.SATURDAY, s.getDay());
        assertEquals(TimeSlot.MORNING, s.getTimeSlot());
    }

    // ---- Revenue ----

    @Test
    public void testRevenue_twoAttendedMembers() {
        Booking b1 = system.bookSession("T001", 1);
        Booking b2 = system.bookSession("T002", 1);
        system.attendLesson(b1.getBookingId(), "ok", 3);
        system.attendLesson(b2.getBookingId(), "ok", 4);
        Session s = system.getSchedule().findSessionById(1);
        // Revenue based on enrolled (capacity) is still in Session; actual income from attended in report
        double expected = 2 * s.getExerciseType().getPricePerSession();
        assertEquals(expected, s.getTotalRevenue(), 0.001);
    }

    // ---- Participant model ----

    @Test
    public void testParticipant_equals_byId() {
        Participant p1 = new Participant("X1", "Alice");
        Participant p2 = new Participant("X1", "Alice copy");
        assertEquals(p1, p2);
    }

    @Test
    public void testParticipant_notEquals_differentId() {
        Participant p1 = new Participant("X1", "Alice");
        Participant p2 = new Participant("X2", "Bob");
        assertNotEquals(p1, p2);
    }


    // ---- Booking lifecycle edge cases ----

    @Test
    public void testCancelBooking_alreadyCancelled_fails() {
        Booking b = system.bookSession("T001", 1);
        system.cancelBooking(b.getBookingId());
        // second cancel on the same booking must be rejected
        assertFalse("Cannot cancel an already-cancelled booking",
            system.cancelBooking(b.getBookingId()));
    }

    @Test
    public void testAttendLesson_onCancelledBooking_fails() {
        Booking b = system.bookSession("T001", 1);
        system.cancelBooking(b.getBookingId());
        // marking a cancelled booking as attended must fail
        assertFalse("Cannot attend a cancelled booking",
            system.attendLesson(b.getBookingId(), "late review", 3));
        assertNotEquals(BookingStatus.ATTENDED, b.getStatus());
    }

    @Test
    public void testChangeBooking_sameSession_fails() {
        Booking b = system.bookSession("T001", 1);
        // changing to the session already booked must be rejected
        assertFalse("Cannot change booking to the same session",
            system.changeBooking(b.getBookingId(), 1));
        // status must remain unchanged
        assertEquals(BookingStatus.BOOKED, b.getStatus());
    }
}
