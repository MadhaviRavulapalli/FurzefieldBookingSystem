public class Booking {

    private static int nextBookingId = 1;

    private int bookingId;
    private Participant participant;
    private Session session;
    private BookingStatus status;
    private String reviewText;
    private int rating;

    public Booking(Participant participant, Session session) {
        this.bookingId   = nextBookingId++;
        this.participant = participant;
        this.session     = session;
        this.status      = BookingStatus.BOOKED;
        this.reviewText  = "";
        this.rating      = 0;
    }

    public static void resetIdCounter() { nextBookingId = 1; }

    public int          getBookingId()   { return bookingId; }
    public Participant  getParticipant() { return participant; }
    public Session      getSession()     { return session; }
    public BookingStatus getStatus()     { return status; }
    public String       getReviewText()  { return reviewText; }
    public int          getRating()      { return rating; }

    public void setSession(Session s)      { this.session = s; }
    public void setStatus(BookingStatus s) { this.status = s; }
    public void setReviewText(String r)    { this.reviewText = r; }
    public void setRating(int r)           { this.rating = r; }

    public boolean isActive() {
        return status == BookingStatus.BOOKED || status == BookingStatus.CHANGED;
    }

    @Override
    public String toString() {
        return "[BK" + bookingId + "] "
            + participant.getFullName()
            + " -> " + session.getExerciseType().getName()
            + " (W" + session.getWeekendNumber()
            + " " + session.getDay().getDisplayName()
            + " " + session.getTimeSlot().getDisplayName() + ")"
            + " | " + status;
    }
}
