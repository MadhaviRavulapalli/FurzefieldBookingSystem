/**
 * Represents a type of group exercise class offered by the
 * Furzefield Leisure Centre. Each exercise type has a fixed
 * price per session regardless of the time slot.
 *
 * @author Madhavi Ravulapalli
 * @version 1.0
 */
public class ExerciseType {

    private String name;
    private double pricePerSession;

    /**
     * Constructs an ExerciseType with the given name and price.
     *
     * @param name            the name of the exercise (e.g. "Yoga")
     * @param pricePerSession the cost per session in pounds
     */
    public ExerciseType(String name, double pricePerSession) {
        this.name = name;
        this.pricePerSession = pricePerSession;
    }

    /**
     * Returns the name of this exercise type.
     */
    public String getName() {
        return name;
    }

    /**
     * Returns the price per session in pounds.
     */
    public double getPricePerSession() {
        return pricePerSession;
    }

    /**
     * Two ExerciseType objects are equal if their names match (case-insensitive).
     */
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof ExerciseType)) return false;
        ExerciseType other = (ExerciseType) obj;
        return this.name.equalsIgnoreCase(other.name);
    }

    @Override
    public int hashCode() {
        return name.toLowerCase().hashCode();
    }

    @Override
    public String toString() {
        return name + " (GBP" + String.format("%.2f", pricePerSession) + " per session)";
    }
}
