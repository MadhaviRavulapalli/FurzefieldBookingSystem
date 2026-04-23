import java.util.ArrayList;
import java.util.HashMap;

public class FLCSystem {

    private HashMap<String, Participant> participants;
    private Schedule schedule;
    private ArrayList<Booking> allBookings;

    public FLCSystem() {
        this.participants = new HashMap<>();
        this.schedule     = new Schedule();
        this.allBookings  = new ArrayList<>();
    }

    // ---- Participant ----

    public boolean registerParticipant(String id, String fullName) {
        if (id == null || id.trim().isEmpty() || fullName == null || fullName.trim().isEmpty()) {
            System.out.println("Registration failed: ID and name must not be empty.");
            return false;
        }
        if (participants.containsKey(id)) {
            System.out.println("ID '" + id + "' already in use.");
            return false;
        }
        participants.put(id, new Participant(id, fullName));
        return true;
    }

    public Participant getParticipant(String id) { return participants.get(id); }
    public ArrayList<Participant> getAllParticipants() { return new ArrayList<>(participants.values()); }
    public int getParticipantCount() { return participants.size(); }
    public HashMap<String, Participant> getParticipantsMap() { return participants; }

    // ---- Booking ----

    public Booking bookSession(String participantId, int sessionId) {
        Participant p = participants.get(participantId);
        Session s = schedule.findSessionById(sessionId);

        if (p == null) { System.out.println("Member not found: " + participantId); return null; }
        if (s == null) { System.out.println("Session not found: " + sessionId); return null; }
        if (s.isFull()) { System.out.println("Session full: " + s.getExerciseType().getName()); return null; }

        // no duplicate active bookings
        for (Booking b : allBookings) {
            if (b.getParticipant().equals(p) && b.getSession().equals(s) && b.isActive()) {
                System.out.println("Duplicate booking not allowed.");
                return null;
            }
        }

        s.enrol(p);
        p.addBooking(s);
        Booking booking = new Booking(p, s);
        allBookings.add(booking);
        return booking;
    }

    public boolean cancelBooking(int bookingId) {
        Booking b = findBookingById(bookingId);
        if (b == null || !b.isActive()) {
            System.out.println("No active booking found with ID BK" + bookingId);
            return false;
        }
        b.getSession().withdraw(b.getParticipant());
        b.getParticipant().removeBooking(b.getSession());
        b.setStatus(BookingStatus.CANCELLED);
        return true;
    }

    public boolean changeBooking(int bookingId, int newSessionId) {
        Booking b = findBookingById(bookingId);
        if (b == null || !b.isActive()) {
            System.out.println("No active booking found with ID BK" + bookingId);
            return false;
        }
        Session newSession = schedule.findSessionById(newSessionId);
        if (newSession == null) { System.out.println("Target session not found."); return false; }
        if (newSession.isFull()) { System.out.println("Target session is full."); return false; }
        if (newSession.equals(b.getSession())) { System.out.println("Already booked in that session."); return false; }

        // release old place
        b.getSession().withdraw(b.getParticipant());
        b.getParticipant().removeBooking(b.getSession());

        // take new place -- same booking ID kept
        newSession.enrol(b.getParticipant());
        b.getParticipant().addBooking(newSession);
        b.setSession(newSession);
        b.setStatus(BookingStatus.CHANGED);
        return true;
    }

    // ---- Attend ----

    public boolean attendLesson(int bookingId, String reviewText, int rating) {
        Booking b = findBookingById(bookingId);
        if (b == null || !b.isActive()) {
            System.out.println("No active booking found with ID BK" + bookingId);
            return false;
        }
        if (rating < 1 || rating > 5) {
            System.out.println("Rating must be 1-5.");
            return false;
        }
        b.setStatus(BookingStatus.ATTENDED);
        b.setReviewText(reviewText);
        b.setRating(rating);
        b.getSession().addFeedback(rating);   // for session average
        return true;
    }

    // ---- Lookup ----

    public Booking findBookingById(int bookingId) {
        for (Booking b : allBookings) {
            if (b.getBookingId() == bookingId) return b;
        }
        return null;
    }

    public ArrayList<Booking> getBookingsForParticipant(String participantId) {
        ArrayList<Booking> result = new ArrayList<>();
        for (Booking b : allBookings) {
            if (b.getParticipant().getParticipantId().equals(participantId)) result.add(b);
        }
        return result;
    }

    public ArrayList<Booking> getAllBookings() { return allBookings; }
    public Schedule getSchedule()              { return schedule; }
}
