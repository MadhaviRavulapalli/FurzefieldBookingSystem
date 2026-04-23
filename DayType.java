/**
 * Represents the two days on which the Furzefield Leisure Centre
 * runs group exercise sessions.
 *
 * @author Madhavi Ravulapalli
 * @version 1.0
 */
public enum DayType {
    SATURDAY("Saturday"),
    SUNDAY("Sunday");

    private final String displayName;

    DayType(String displayName) {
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
