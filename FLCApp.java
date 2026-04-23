import java.util.ArrayList;
import java.util.Scanner;

public class FLCApp {

    private static FLCSystem system = new FLCSystem();
    private static Scanner   input  = new Scanner(System.in);
    private static Participant currentMember = null;

    public static void main(String[] args) {
        seedMembers();
        System.out.println("============================================");
        System.out.println("  Furzefield Leisure Centre Booking System");
        System.out.println("============================================");
        selectMember();
        mainMenu();
        System.out.println("Goodbye!");
    }

    // Pre-register 10 members
    private static void seedMembers() {
        system.registerParticipant("MBR001", "Alice Thompson");
        system.registerParticipant("MBR002", "Ben Okafor");
        system.registerParticipant("MBR003", "Clara Hughes");
        system.registerParticipant("MBR004", "David Patel");
        system.registerParticipant("MBR005", "Emma Lawson");
        system.registerParticipant("MBR006", "Frank Carroll");
        system.registerParticipant("MBR007", "Grace Kim");
        system.registerParticipant("MBR008", "Harry Singh");
        system.registerParticipant("MBR009", "Isla Brennan");
        system.registerParticipant("MBR010", "James Nwankwo");
    }

    // Member login
    private static void selectMember() {
        System.out.println("\nRegistered members:");
        for (Participant p : system.getAllParticipants()) {
            System.out.println("  " + p);
        }
        while (currentMember == null) {
            System.out.print("Enter your Member ID: ");
            String id = input.nextLine().trim();
            currentMember = system.getParticipant(id);
            if (currentMember == null) System.out.println("ID not found. Try again.");
        }
        System.out.println("Welcome, " + currentMember.getFullName() + "!\n");
    }

    // Main menu loop
    private static void mainMenu() {
        boolean running = true;
        while (running) {
            System.out.println("\n--- MAIN MENU ---");
            System.out.println("1. View Timetable");
            System.out.println("2. Book a Lesson");
            System.out.println("3. Change / Cancel a Booking");
            System.out.println("4. Attend a Lesson");
            System.out.println("5. Monthly Lesson Report");
            System.out.println("6. Monthly Champion Exercise Report");
            System.out.println("0. Exit");
            System.out.print("Choose: ");
            String choice = input.nextLine().trim();
            if      (choice.equals("1")) viewTimetable();
            else if (choice.equals("2")) bookLesson();
            else if (choice.equals("3")) changeOrCancel();
            else if (choice.equals("4")) attendLesson();
            else if (choice.equals("5")) monthlyLessonReport();
            else if (choice.equals("6")) monthlyIncomeReport();
            else if (choice.equals("0")) running = false;
            else System.out.println("Invalid option. Please try again.");
        }
    }

    // Option 1: View Timetable (by day OR by exercise name)
    private static void viewTimetable() {
        System.out.println("\n  How would you like to view the timetable?");
        System.out.println("  (a) By Day");
        System.out.println("  (b) By Exercise Name");
        System.out.print("  Choose: ");
        String c = input.nextLine().trim().toLowerCase();
        if (c.equals("a")) {
            System.out.print("  Day (Saturday or Sunday): ");
            String day = input.nextLine().trim().toLowerCase();
            DayType chosen = day.startsWith("sat") ? DayType.SATURDAY : DayType.SUNDAY;
            ArrayList<Session> sessions = system.getSchedule().getSessionsByDay(chosen);
            System.out.println("\n  All " + chosen.getDisplayName() + " sessions:");
            for (Session s : sessions) System.out.println("  " + s);
        } else {
            System.out.println("  Available exercises: Yoga, Zumba, Pilates, BodyBlitz, Spinning");
            System.out.print("  Exercise name: ");
            String name = input.nextLine().trim();
            ArrayList<Session> sessions = system.getSchedule().getSessionsByExerciseName(name);
            if (sessions.isEmpty()) {
                System.out.println("  No sessions found for: " + name);
                return;
            }
            System.out.println("\n  All '" + name + "' sessions:");
            for (Session s : sessions) System.out.println("  " + s);
        }
    }

    // Option 2: Book a lesson
    private static void bookLesson() {
        viewTimetable();
        System.out.print("\n  Enter Session ID to book: ");
        int sessionId = readInt();
        Booking b = system.bookSession(currentMember.getParticipantId(), sessionId);
        if (b != null) {
            System.out.println("  Booked successfully! " + b);
        }
    }

    // Option 3: Change or Cancel a booking
    private static void changeOrCancel() {
        showMyBookings();
        if (system.getBookingsForParticipant(currentMember.getParticipantId()).isEmpty()) return;
        System.out.print("\n  Enter Booking ID (number only, e.g. 3 for BK3): ");
        int bookingId = readInt();
        System.out.println("  (a) Change to a different lesson");
        System.out.println("  (b) Cancel this booking");
        System.out.print("  Choose: ");
        String c = input.nextLine().trim().toLowerCase();
        if (c.equals("a")) {
            viewTimetable();
            System.out.print("\n  Enter new Session ID: ");
            int newSessionId = readInt();
            boolean ok = system.changeBooking(bookingId, newSessionId);
            if (ok) {
                System.out.println("  Booking changed. Booking ID BK" + bookingId + " is kept.");
            } else {
                System.out.println("  Change failed. Please try again.");
            }
        } else {
            boolean ok = system.cancelBooking(bookingId);
            System.out.println(ok ? "  Booking BK" + bookingId + " cancelled." : "  Cancel failed.");
        }
    }

    // Option 4: Attend a lesson
    private static void attendLesson() {
        showMyBookings();
        if (system.getBookingsForParticipant(currentMember.getParticipantId()).isEmpty()) return;
        System.out.print("\n  Enter Booking ID to mark as attended: ");
        int bookingId = readInt();
        System.out.print("  Write your review (a few words about the lesson): ");
        String review = input.nextLine().trim();
        System.out.print("  Rating (1=Very Dissatisfied, 2=Dissatisfied, 3=Ok, 4=Satisfied, 5=Very Satisfied): ");
        int rating = readInt();
        boolean ok = system.attendLesson(bookingId, review, rating);
        if (ok) {
            System.out.println("  Lesson attended! Review and rating recorded. Thank you.");
        } else {
            System.out.println("  Could not mark as attended. Check booking ID and rating (1-5).");
        }
    }

    // Option 5: Monthly lesson report
    private static void monthlyLessonReport() {
        int month = chooseMonth();
        ReportGenerator.printAttendanceReport(system.getSchedule(), system.getAllBookings(), month);
    }

    // Option 6: Monthly income report
    private static void monthlyIncomeReport() {
        int month = chooseMonth();
        ReportGenerator.printIncomeReport(system.getSchedule(), system.getAllBookings(), month);
    }

    // Show current member's bookings
    private static void showMyBookings() {
        ArrayList<Booking> mine = system.getBookingsForParticipant(
            currentMember.getParticipantId());
        System.out.println("\n  Your current bookings:");
        if (mine.isEmpty()) {
            System.out.println("  (You have no bookings yet)");
            return;
        }
        for (Booking b : mine) System.out.println("  " + b);
    }

    private static int chooseMonth() {
        System.out.print("  Select month (1 = Weekends 1-4,  2 = Weekends 5-8): ");
        String m = input.nextLine().trim();
        return m.equals("2") ? 2 : 1;
    }

    private static int readInt() {
        try {
            return Integer.parseInt(input.nextLine().trim());
        } catch (NumberFormatException e) {
            System.out.println("  Invalid number, defaulting to 0.");
            return 0;
        }
    }
}
