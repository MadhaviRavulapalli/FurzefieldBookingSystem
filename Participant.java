import java.util.ArrayList;

/**
 * Represents a member of the Furzefield Leisure Centre who can
 * book group exercise sessions.
 *
 * @author Madhavi Ravulapalli
 * @version 1.0
 */
public class Participant {

    private String participantId;
    private String fullName;
    private ArrayList<Session> bookedSessions;

    /**
     * Constructs a new Participant.
     *
     * @param participantId a unique identifier (e.g. "MBR001")
     * @param fullName      the participant's full name
     */
    public Participant(String participantId, String fullName) {
        this.participantId  = participantId;
        this.fullName       = fullName;
        this.bookedSessions = new ArrayList<>();
    }

    // ---- Getters ----

    public String getParticipantId() { return participantId; }
    public String getFullName()      { return fullName; }

    /** Returns the list of sessions this participant has booked. */
    public ArrayList<Session> getBookedSessions() {
        return bookedSessions;
    }

    // ---- Booking management ----

    /**
     * Adds a session to this participant's booking list.
     *
     * @param session the session to add
     * @return true if added; false if already booked
     */
    public boolean addBooking(Session session) {
        if (!bookedSessions.contains(session)) {
            bookedSessions.add(session);
            return true;
        }
        return false;
    }

    /**
     * Removes a session from this participant's booking list.
     *
     * @param session the session to cancel
     * @return true if the session was found and removed
     */
    public boolean removeBooking(Session session) {
        return bookedSessions.remove(session);
    }

    /** Returns true if this participant has a booking for the specified session. */
    public boolean hasBookingFor(Session session) {
        return bookedSessions.contains(session);
    }

    /** Returns the number of sessions currently booked by this participant. */
    public int getTotalBookings() {
        return bookedSessions.size();
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof Participant)) return false;
        return participantId.equals(((Participant) obj).participantId);
    }

    @Override
    public int hashCode() {
        return participantId.hashCode();
    }

    @Override
    public String toString() {
        return "[" + participantId + "] " + fullName
               + " | Bookings: " + bookedSessions.size();
    }
}
