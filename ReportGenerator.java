import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class ReportGenerator {

    private static final String LINE =
        "----------------------------------------------------------------";
    private static final String THICK =
        "================================================================";

    // counts bookings with ATTENDED status for a given session
    private static int countAttended(ArrayList<Booking> allBookings, Session session) {
        int count = 0;
        for (Booking b : allBookings) {
            if (b.getSession().equals(session) && b.getStatus() == BookingStatus.ATTENDED) count++;
        }
        return count;
    }

    // ---- Report 1: Attendance & Rating (month = 1 or 2, 4 weekends each) ----

    public static void printAttendanceReport(Schedule schedule,
                                              ArrayList<Booking> allBookings,
                                              int month) {
        int startWeekend = (month == 1) ? 1 : 5;
        int endWeekend   = startWeekend + 3;

        System.out.println("\n" + THICK);
        System.out.println("   FLC ATTENDANCE & RATING REPORT  --  Month " + month);
        System.out.println(THICK);
        System.out.printf("  %-8s %-10s %-18s %-12s %-10s %-12s%n",
            "Weekend", "Day", "Time Slot", "Exercise", "Attended", "Avg Rating");
        System.out.println(LINE);

        for (int w = startWeekend; w <= endWeekend; w++) {
            for (Session s : schedule.getSessionsForWeekend(w)) {
                int attended = countAttended(allBookings, s);
                String rating = s.getFeedbackScores().isEmpty()
                    ? "N/A"
                    : String.format("%.2f/5", s.getAverageRating());
                System.out.printf("  %-8s %-10s %-18s %-12s %-10d %s%n",
                    "Week " + w,
                    s.getDay().getDisplayName(),
                    s.getTimeSlot().getDisplayName(),
                    s.getExerciseType().getName(),
                    attended, rating);
            }
            System.out.println(LINE);
        }
        System.out.println(THICK + "\n");
    }

    // ---- Report 2: Income by exercise type ----

    public static void printIncomeReport(Schedule schedule,
                                          ArrayList<Booking> allBookings,
                                          int month) {
        int startWeekend = (month == 1) ? 1 : 5;
        int endWeekend   = startWeekend + 3;

        HashMap<String, Double>  incomeMap   = new HashMap<>();
        HashMap<String, Integer> bookingMap  = new HashMap<>();

        for (Session s : schedule.getAllSessions()) {
            if (s.getWeekendNumber() < startWeekend || s.getWeekendNumber() > endWeekend) continue;
            String name    = s.getExerciseType().getName();
            int    attended = countAttended(allBookings, s);
            double revenue  = attended * s.getExerciseType().getPricePerSession();
            incomeMap.put(name,  incomeMap.getOrDefault(name, 0.0) + revenue);
            bookingMap.put(name, bookingMap.getOrDefault(name, 0)  + attended);
        }

        System.out.println("\n" + THICK);
        System.out.println("   FLC INCOME REPORT  --  Month " + month);
        System.out.println(THICK);
        System.out.printf("  %-14s %-16s %-16s%n", "Exercise", "Attended", "Total Income");
        System.out.println(LINE);

        String topExercise = null;
        double topIncome   = -1;

        for (Map.Entry<String, Double> e : incomeMap.entrySet()) {
            System.out.printf("  %-14s %-16d GBP%.2f%n",
                e.getKey(), bookingMap.get(e.getKey()), e.getValue());
            if (e.getValue() > topIncome) { topIncome = e.getValue(); topExercise = e.getKey(); }
        }

        System.out.println(LINE);
        System.out.printf("  HIGHEST INCOME: %s  (GBP%.2f)%n", topExercise, topIncome);
        System.out.println(THICK + "\n");
    }
}
