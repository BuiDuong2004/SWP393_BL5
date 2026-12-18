package common;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;

public final class Filters {

    private Filters() {
    }

    /** "2026-12-15" -> LocalDate; rỗng hoặc sai định dạng -> null. */
    public static LocalDate date(String s) {
        try {
            return s == null || s.trim().isEmpty() ? null : LocalDate.parse(s.trim());
        } catch (Exception e) {
            return null;
        }
    }

    /** true nếu q rỗng, hoặc q (không phân biệt hoa thường) nằm trong một trong các giá trị. */
    public static boolean matches(String q, Object... fields) {
        if (q == null || q.trim().isEmpty()) {
            return true;
        }
        String k = q.trim().toLowerCase();
        for (Object f : fields) {
            if (f != null && f.toString().toLowerCase().contains(k)) {
                return true;
            }
        }
        return false;
    }

    /** true nếu ngày của mốc thời gian nằm trong [from, to]; from/to null = không giới hạn. */
    public static boolean inRange(Object time, LocalDate from, LocalDate to) {
        if (from == null && to == null) {
            return true;
        }
        if (!(time instanceof Date)) {
            return false;
        }
        LocalDate d = Instant.ofEpochMilli(((Date) time).getTime()).atZone(ZoneId.systemDefault()).toLocalDate();
        return (from == null || !d.isBefore(from)) && (to == null || !d.isAfter(to));
    }
}