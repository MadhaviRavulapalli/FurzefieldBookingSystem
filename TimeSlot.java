/**
 * Represents the three available time slots for exercise sessions
 * at the Furzefield Leisure Centre.
 *
 * @author Madhavi Ravulapalli
 * @version 1.0
 */
public enum TimeSlot {
    MORNING("Morning (09:00)"),
    AFTERNOON("Afternoon (13:00)"),
    EVENING("Evening (18:00)");

    private final String displayName;

    TimeSlot(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    @Override
    public String toString() {
        return displayName;
    }
}
