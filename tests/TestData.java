package registration;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Shared fixtures. Every test gets a fresh Registry loaded from the seed data. */
final class TestData {
    private TestData() { }

    static final String[] DAYS = {"SUN", "MON", "TUE", "WED", "THU"};

    static Registry fresh() {
        try {
            return DataLoader.load(Paths.get("data"));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /** Adds a student. grades are "CODE:GRADE" pairs. */
    static Student addStudent(Registry r, String id, double gpa, int creditsDone, String... grades) {
        Map<String, String> completed = new LinkedHashMap<>();
        for (String g : grades) {
            String[] p = g.split(":");
            completed.put(p[0], p[1]);
        }
        Student s = new Student(id, "Test " + id, gpa, creditsDone, completed);
        r.students.put(id, s);
        return s;
    }

    /** Section id of the i-th filler (1..10): 3 credits, no prerequisites, no two ever clash. */
    static String filler(int i) {
        return String.format("XT%02d-01", i);
    }

    /** Creates n filler courses/sections XT01..XTnn (3 credits each, unique weekly slots). */
    static void addFillers(Registry r, int n) {
        for (int i = 1; i <= n; i++) {
            String code = String.format("XT%02d", i);
            r.courses.put(code, new Course(code, "Filler " + i, 3, new ArrayList<>()));
            String day = DAYS[(i - 1) % 5];
            String slot = (i <= 5) ? "08:00-08:50" : "10:00-10:50";
            List<MeetingTime> m = new ArrayList<>();
            m.add(MeetingTime.parse(day + " " + slot));
            r.sections.put(filler(i), new Section(filler(i), code, 30, m, 0));
        }
    }

    /** A 4-credit course whose single slot (SUN 08:00-08:50) clashes with filler 1. */
    static void addClashingFourCreditSection(Registry r) {
        r.courses.put("XT40", new Course("XT40", "Four credit", 4, new ArrayList<>()));
        List<MeetingTime> m = new ArrayList<>();
        m.add(MeetingTime.parse("SUN 08:00-08:50"));
        r.sections.put("XT40-01", new Section("XT40-01", "XT40", 30, m, 0));
    }

    static Course course(String code, int credits, String... prereqs) {
        return new Course(code, "Course " + code, credits, List.of(prereqs));
    }

    static Student plainStudent(double gpa, int creditsDone, String... grades) {
        Map<String, String> completed = new LinkedHashMap<>();
        for (String g : grades) {
            String[] p = g.split(":");
            completed.put(p[0], p[1]);
        }
        return new Student("999999", "Test Student", gpa, creditsDone, completed);
    }
}
