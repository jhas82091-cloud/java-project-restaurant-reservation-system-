package util;

/** The fixed time slots a table can be booked for. Each booking uses exactly one slot. */
public class TimeSlots {

    public static final String[] ALL = {"12:00", "14:00", "18:00", "20:00"};

    private TimeSlots() {
    }

    public static boolean isValid(String slot) {
        for (String s : ALL) {
            if (s.equals(slot)) {
                return true;
            }
        }
        return false;
    }
}
