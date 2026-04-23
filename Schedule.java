import java.util.ArrayList;

/**
 * Holds the complete timetable for the Furzefield Leisure Centre across
 * 8 weekends (48 sessions total). Each weekend has two days (Saturday and Sunday),
 * each with three time slots (Morning, Afternoon, Evening).
 *
 * Five exercise types are offered, rotated across slots to create variety.
 *
 * @author Madhavi Ravulapalli
 * @version 1.0
 */
public class Schedule {

    // ---- Exercise Types offered by FLC ----
    public static final ExerciseType YOGA      = new ExerciseType("Yoga",      8.00);
    public static final ExerciseType ZUMBA     = new ExerciseType("Zumba",    10.00);
    public static final ExerciseType PILATES   = new ExerciseType("Pilates",   9.00);
    public static final ExerciseType BODYBLITZ = new ExerciseType("BodyBlitz",12.00);
    public static final ExerciseType SPINNING  = new ExerciseType("Spinning", 11.00);

    private static final int TOTAL_WEEKENDS = 8;

    /**
     * Timetable pattern indexed as [weekendIndex][dayIndex][slotIndex].
     * dayIndex  : 0 = Saturday, 1 = Sunday
     * slotIndex : 0 = Morning, 1 = Afternoon, 2 = Evening
     *
     * Five different exercise types rotate to ensure each type appears
     * multiple times and all four required types are well represented.
     */
    private static final ExerciseType[][][] TIMETABLE = {
        // Weekend 1
        { {YOGA,      PILATES,   SPINNING},
          {ZUMBA,     BODYBLITZ, YOGA    } },
        // Weekend 2
        { {ZUMBA,     BODYBLITZ, YOGA    },
          {PILATES,   SPINNING,  ZUMBA   } },
        // Weekend 3
        { {PILATES,   YOGA,      ZUMBA   },
          {BODYBLITZ, YOGA,      SPINNING} },
        // Weekend 4
        { {BODYBLITZ, SPINNING,  PILATES },
          {YOGA,      ZUMBA,     BODYBLITZ} },
        // Weekend 5
        { {SPINNING,  ZUMBA,     BODYBLITZ},
          {ZUMBA,     PILATES,   YOGA    } },
        // Weekend 6
        { {YOGA,      PILATES,   SPINNING},
          {BODYBLITZ, YOGA,      ZUMBA   } },
        // Weekend 7
        { {ZUMBA,     BODYBLITZ, YOGA    },
          {SPINNING,  ZUMBA,     PILATES } },
        // Weekend 8
        { {PILATES,   SPINNING,  ZUMBA   },
          {YOGA,      BODYBLITZ, SPINNING} }
    };

    private ArrayList<Session> allSessions;

    /**
     * Constructs the full schedule, creating all 48 sessions.
     */
    public Schedule() {
        allSessions = new ArrayList<>();
        buildAllSessions();
    }

    /**
     * Iterates over weekends, days and slots to create Session objects
     * according to the TIMETABLE pattern.
     */
    private void buildAllSessions() {
        DayType[]  days  = { DayType.SATURDAY, DayType.SUNDAY };
        TimeSlot[] slots = { TimeSlot.MORNING, TimeSlot.AFTERNOON, TimeSlot.EVENING };

        for (int w = 0; w < TOTAL_WEEKENDS; w++) {
            for (int d = 0; d < days.length; d++) {
                for (int s = 0; s < slots.length; s++) {
                    ExerciseType exercise = TIMETABLE[w][d][s];
                    allSessions.add(new Session(exercise, slots[s], days[d], w + 1));
                }
            }
        }
    }

    // ---- Lookup methods ----

    /** Returns every session in the schedule (all 48). */
    public ArrayList<Session> getAllSessions() {
        return allSessions;
    }

    /**
     * Finds a session by its unique session ID.
     *
     * @param id the session ID to search for
     * @return the matching Session, or null if not found
     */
    public Session findSessionById(int id) {
        for (Session s : allSessions) {
            if (s.getSessionId() == id) return s;
        }
        return null;
    }

    /**
     * Returns all sessions that match a given exercise name (case-insensitive).
     *
     * @param exerciseName the name to search for
     * @return list of matching sessions
     */
    public ArrayList<Session> getSessionsByExerciseName(String exerciseName) {
        ArrayList<Session> result = new ArrayList<>();
        for (Session s : allSessions) {
            if (s.getExerciseType().getName().equalsIgnoreCase(exerciseName)) {
                result.add(s);
            }
        }
        return result;
    }

    /**
     * Returns all sessions belonging to a specific weekend number.
     *
     * @param weekendNumber the weekend to filter by (1-8)
     * @return list of sessions for that weekend
     */
    public ArrayList<Session> getSessionsForWeekend(int weekendNumber) {
        ArrayList<Session> result = new ArrayList<>();
        for (Session s : allSessions) {
            if (s.getWeekendNumber() == weekendNumber) result.add(s);
        }
        return result;
    }

    /**
     * Returns all sessions on a specific day across all weekends.
     *
     * @param day Saturday or Sunday
     * @return list of matching sessions
     */
    public ArrayList<Session> getSessionsByDay(DayType day) {
        ArrayList<Session> result = new ArrayList<>();
        for (Session s : allSessions) {
            if (s.getDay() == day) result.add(s);
        }
        return result;
    }

    /** Returns the total number of weekends covered by this schedule. */
    public int getTotalWeekends() {
        return TOTAL_WEEKENDS;
    }

    /** Returns the total number of sessions in the schedule. */
    public int getTotalSessions() {
        return allSessions.size();
    }

    /**
     * Prints the full timetable to System.out.
     */
    public void displayTimetable() {
        System.out.println("============================================================");
        System.out.println("          FURZEFIELD LEISURE CENTRE - FULL TIMETABLE        ");
        System.out.println("============================================================");
        for (int w = 1; w <= TOTAL_WEEKENDS; w++) {
            System.out.println("\n  --- Weekend " + w + " ---");
            for (Session s : getSessionsForWeekend(w)) {
                System.out.println("  " + s);
            }
        }
        System.out.println("============================================================");
        System.out.println("  Total sessions: " + allSessions.size());
        System.out.println("============================================================\n");
    }
}
