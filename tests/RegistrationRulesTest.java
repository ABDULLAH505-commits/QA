package registration;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * IS 1476 group project - rule-level and registry-level tests for R1-R7 and N1.
 * Designed from REQUIREMENTS.md. IDs (TC-...) map to the traceability matrix.
 */
public class RegistrationRulesTest {

    private Registry reg;

    @BeforeEach
    void setUp() {
        reg = TestData.fresh();
    }

    // ===================== R1 - credit-hour load (rule level) =====================

    @Test @DisplayName("TC-R1-01 R1.1 BVA: 15+3=18 is within the standard limit")
    void standardLoadExactlyAtLimitIsAllowed() {
        assertFalse(RegistrationRules.exceedsCreditLimit(15, 3, 18));
    }

    @Test @DisplayName("TC-R1-02 R1.1 BVA: 16+3=19 exceeds the standard limit")
    void standardLoadOneOverLimitIsRejected() {
        assertTrue(RegistrationRules.exceedsCreditLimit(16, 3, 18));
    }

    @Test @DisplayName("TC-R1-03 R1.1 BVA: 14+3=17 is within the standard limit")
    void standardLoadOneUnderLimitIsAllowed() {
        assertFalse(RegistrationRules.exceedsCreditLimit(14, 3, 18));
    }

    @Test @DisplayName("TC-R1-04 R1.2 BVA: 9+3=12 is within the warning limit")
    void warningLoadExactlyAtLimitIsAllowed() {
        assertFalse(RegistrationRules.exceedsCreditLimit(9, 3, 12));
    }

    @Test @DisplayName("TC-R1-05 R1.2 BVA: 10+3=13 exceeds the warning limit")
    void warningLoadOneOverLimitIsRejected() {
        assertTrue(RegistrationRules.exceedsCreditLimit(10, 3, 12));
    }

    @Test @DisplayName("TC-R1-06 R1.2 BVA: 8+3=11 is within the warning limit")
    void warningLoadOneUnderLimitIsAllowed() {
        assertFalse(RegistrationRules.exceedsCreditLimit(8, 3, 12));
    }

    @Test @DisplayName("TC-R1-07 R1.3 BVA: 18+3=21 is within the graduating limit")
    void graduatingLoadExactlyAtLimitIsAllowed() {
        assertFalse(RegistrationRules.exceedsCreditLimit(18, 3, 21));
    }

    @Test @DisplayName("TC-R1-08 R1.3 BVA: 19+3=22 exceeds the graduating limit")
    void graduatingLoadOneOverLimitIsRejected() {
        assertTrue(RegistrationRules.exceedsCreditLimit(19, 3, 21));
    }

    @Test @DisplayName("TC-R1-09 R1.3 BVA: 17+3=20 is within the graduating limit")
    void graduatingLoadOneUnderLimitIsAllowed() {
        assertFalse(RegistrationRules.exceedsCreditLimit(17, 3, 21));
    }

    @Test @DisplayName("TC-R1-10 R1.2 BVA: GPA 1.99 is on warning, limit 12")
    void gpaJustBelowTwoGetsWarningLimit() {
        assertEquals(12, RegistrationRules.maxCreditsFor(TestData.plainStudent(1.99, 60)));
    }

    @Test @DisplayName("TC-R1-11 R1.2 BVA: GPA exactly 2.00 is not on warning, limit 18")
    void gpaExactlyTwoGetsStandardLimit() {
        assertEquals(18, RegistrationRules.maxCreditsFor(TestData.plainStudent(2.00, 60)));
    }

    @Test @DisplayName("TC-R1-12 R1.2 BVA: GPA 2.01 gets the standard limit 18")
    void gpaJustAboveTwoGetsStandardLimit() {
        assertEquals(18, RegistrationRules.maxCreditsFor(TestData.plainStudent(2.01, 60)));
    }

    @Test @DisplayName("TC-R1-13 R1.3/R1.4 BVA: 21 credits remaining (113 done) is graduating, limit 21")
    void twentyOneRemainingIsGraduating() {
        assertEquals(21, RegistrationRules.maxCreditsFor(TestData.plainStudent(3.0, 113)));
    }

    @Test @DisplayName("TC-R1-14 R1.3/R1.4 BVA: 22 credits remaining (112 done) is not graduating, limit 18")
    void twentyTwoRemainingIsNotGraduating() {
        assertEquals(18, RegistrationRules.maxCreditsFor(TestData.plainStudent(3.0, 112)));
    }

    @Test @DisplayName("TC-R1-15 R1.3/R1.4 BVA: 20 credits remaining (114 done) is graduating, limit 21")
    void twentyRemainingIsGraduating() {
        assertEquals(21, RegistrationRules.maxCreditsFor(TestData.plainStudent(3.0, 114)));
    }

    @Test @DisplayName("TC-R1-16 R1.2/R1.3 ASSUMPTION A-01: warning + graduating student gets 12 (R1.2 prevails)")
    void warningStudentWhoIsAlsoGraduatingIsHeldToTwelve() {
        // Spec section 5 says graduating students get 21 'regardless of any other limit' - contradicts R1.2.
        // Assumption pending client answer (see D2, Q1): the stricter academic-warning limit prevails.
        assertEquals(12, RegistrationRules.maxCreditsFor(TestData.plainStudent(1.50, 120)));
    }

    // ===================== R1 - credit-hour load (registry level, system behaviour) =====================

    private int register(String student, int upToFiller) {
        int accepted = 0;
        for (int i = 1; i <= upToFiller; i++) {
            if (reg.register(student, TestData.filler(i)).success) {
                accepted++;
            }
        }
        return accepted;
    }

    @Test @DisplayName("TC-R1-17 R1.1 system: standard student can build a schedule of exactly 18 credits")
    void standardStudentCanReachEighteenCredits() {
        TestData.addFillers(reg, 10);
        TestData.addStudent(reg, "700001", 3.05, 92);
        register("700001", 6);
        assertEquals(18, reg.currentCredits("700001"));
    }

    @Test @DisplayName("TC-R1-18 R1.1 system: the 19th credit hour is refused for a standard student")
    void standardStudentCannotExceedEighteenCredits() {
        TestData.addFillers(reg, 10);
        TestData.addStudent(reg, "700001", 3.05, 92);
        register("700001", 6);
        assertFalse(reg.register("700001", TestData.filler(7)).success);
    }

    @Test @DisplayName("TC-R1-19 R1.2 system: warning student can reach exactly 12 credits")
    void warningStudentCanReachTwelveCredits() {
        TestData.addFillers(reg, 10);
        TestData.addStudent(reg, "700002", 1.75, 70);
        register("700002", 4);
        assertEquals(12, reg.currentCredits("700002"));
    }

    @Test @DisplayName("TC-R1-20 R1.3 system: graduating student can reach exactly 21 credits")
    void graduatingStudentCanReachTwentyOneCredits() {
        TestData.addFillers(reg, 10);
        TestData.addStudent(reg, "700003", 3.0, 113);
        register("700003", 7);
        assertEquals(21, reg.currentCredits("700003"));
    }

    @Test @DisplayName("TC-R1-21 R1.3 system: the 22nd credit hour is refused for a graduating student")
    void graduatingStudentCannotExceedTwentyOneCredits() {
        TestData.addFillers(reg, 10);
        TestData.addStudent(reg, "700003", 3.0, 113);
        register("700003", 7);
        assertFalse(reg.register("700003", TestData.filler(8)).success);
    }

    // ===================== R2 - prerequisites =====================

    @Test @DisplayName("TC-R2-01 R2.1: no prerequisites means the course is open")
    void courseWithoutPrerequisitesIsOpen() {
        assertTrue(RegistrationRules.hasSatisfiedPrerequisites(
                TestData.plainStudent(3.0, 60), TestData.course("IS1130", 3)));
    }

    @Test @DisplayName("TC-R2-02 R2.2 BVA: grade D (lowest pass) satisfies a prerequisite")
    void gradeDSatisfiesPrerequisite() {
        assertTrue(RegistrationRules.hasSatisfiedPrerequisites(
                TestData.plainStudent(3.0, 60, "IS1235:D"), TestData.course("IS1241", 3, "IS1235")));
    }

    @Test @DisplayName("TC-R2-03 R2.2 BVA: grade F does not satisfy a prerequisite")
    void gradeFDoesNotSatisfyPrerequisite() {
        assertFalse(RegistrationRules.hasSatisfiedPrerequisites(
                TestData.plainStudent(3.0, 60, "IS1235:F"), TestData.course("IS1241", 3, "IS1235")));
    }

    @Test @DisplayName("TC-R2-04 R2.1: a prerequisite never taken is not satisfied")
    void missingPrerequisiteIsNotSatisfied() {
        assertFalse(RegistrationRules.hasSatisfiedPrerequisites(
                TestData.plainStudent(3.0, 60), TestData.course("IS1241", 3, "IS1235")));
    }

    @Test @DisplayName("TC-R2-05 R2.1: with two prerequisites, passing only the first is not enough")
    void onlyFirstOfTwoPrerequisitesPassedIsRefused() {
        assertFalse(RegistrationRules.hasSatisfiedPrerequisites(
                TestData.plainStudent(3.0, 60, "IS1130:B"), TestData.course("IS1220", 4, "IS1130", "CS1242")));
    }

    @Test @DisplayName("TC-R2-06 R2.1: with two prerequisites, passing only the second is not enough")
    void onlySecondOfTwoPrerequisitesPassedIsRefused() {
        assertFalse(RegistrationRules.hasSatisfiedPrerequisites(
                TestData.plainStudent(3.0, 60, "CS1242:B"), TestData.course("IS1220", 4, "IS1130", "CS1242")));
    }

    @Test @DisplayName("TC-R2-07 R2.1: with two prerequisites, passing both is accepted")
    void bothPrerequisitesPassedIsAccepted() {
        assertTrue(RegistrationRules.hasSatisfiedPrerequisites(
                TestData.plainStudent(3.0, 60, "IS1130:B", "CS1242:C"), TestData.course("IS1220", 4, "IS1130", "CS1242")));
    }

    @Test @DisplayName("TC-R2-08 R2.1 system: Abdullah (has IS1130, lacks CS1242) cannot register in IS1220-01")
    void studentMissingSecondPrerequisiteCannotRegisterInSystem() {
        assertFalse(reg.register("440105", "IS1220-01").success);
    }

    @Test @DisplayName("TC-R2-09 R2.1 system: Abdullah cannot register in IS1474-01 (IS1220 not completed)")
    void studentMissingSinglePrerequisiteCannotRegisterInSystem() {
        RegistrationResult r = reg.register("440105", "IS1474-01");
        assertEquals("R2-PREREQUISITE", r.ruleCode);
    }

    // ===================== R3 - section capacity =====================

    @Test @DisplayName("TC-R3-01 R3.1/R3.2 BVA: the last seat (29 of 30 taken) can be taken")
    void lastSeatCanBeTaken() {
        assertTrue(reg.register("440102", "IS1476-02").success);
    }

    @Test @DisplayName("TC-R3-02 R3.1/R3.2 BVA: a section with 30 of 30 seats taken refuses the next student")
    void fullSectionRefusesNextStudent() {
        reg.register("440102", "IS1476-02");
        assertEquals("R3-CAPACITY", reg.register("440104", "IS1476-02").ruleCode);
    }

    @Test @DisplayName("TC-R3-03 R3.3: dropping returns the seat immediately")
    void droppingReturnsTheSeat() {
        reg.register("440102", "IS1476-02");
        reg.drop("440102", "IS1476-02");
        assertEquals(29, reg.sections.get("IS1476-02").enrolled());
    }

    @Test @DisplayName("TC-R3-04 R3.3: a seat freed by a drop can be taken by another student")
    void freedSeatCanBeReused() {
        reg.register("440102", "IS1476-02");
        reg.drop("440102", "IS1476-02");
        assertTrue(reg.register("440104", "IS1476-02").success);
    }

    @Test @DisplayName("TC-R3-05 R3.2: a registration refused for a time clash must not consume a seat")
    void refusedRegistrationDoesNotConsumeSeat() {
        reg.register("440102", "IS1489-01");              // MON/WED 09:30-10:50
        reg.register("440102", "IS1476-02");              // MON/WED 10:00-11:20 -> clash, refused
        assertEquals(29, reg.sections.get("IS1476-02").enrolled());
    }

    @Test @DisplayName("TC-R3-06 R3.1: after a refused clash, the last seat is still available to others")
    void seatStillAvailableAfterRefusedClash() {
        reg.register("440102", "IS1489-01");
        reg.register("440102", "IS1476-02");
        assertTrue(reg.register("440104", "IS1476-02").success);
    }

    @Test @DisplayName("TC-R3-07 R3.1: a registration refused for the credit limit must not consume a seat")
    void creditRefusalDoesNotConsumeSeat() {
        TestData.addFillers(reg, 10);
        TestData.addStudent(reg, "700004", 1.75, 70);
        for (int i = 1; i <= 5; i++) {
            reg.register("700004", TestData.filler(i));   // fifth must be refused (would be 15 > 12)
        }
        int total = 0;
        for (int i = 1; i <= 5; i++) {
            total += reg.sections.get(TestData.filler(i)).enrolled();
        }
        assertEquals(reg.sectionIdsFor("700004").size(), total);
    }

    // ===================== R4 - timetable conflicts =====================

    private boolean overlap(String a, String b) {
        return MeetingTime.parse(a).overlaps(MeetingTime.parse(b));
    }

    @Test @DisplayName("TC-R4-01 R4.2 EP: same times on different days do not conflict")
    void differentDaysDoNotConflict() {
        assertFalse(overlap("SUN 08:00-09:20", "MON 08:00-09:20"));
    }

    @Test @DisplayName("TC-R4-02 R4.2 BVA: end minute equals start minute (touching) does not conflict")
    void touchingSessionsDoNotConflict() {
        assertFalse(overlap("SUN 10:00-10:50", "SUN 10:50-11:40"));
    }

    @Test @DisplayName("TC-R4-03 R4.2 BVA: touching in the other order does not conflict")
    void touchingSessionsReversedDoNotConflict() {
        assertFalse(overlap("SUN 10:50-11:40", "SUN 10:00-10:50"));
    }

    @Test @DisplayName("TC-R4-04 R4.2 BVA: a one-minute overlap conflicts")
    void oneMinuteOverlapConflicts() {
        assertTrue(overlap("SUN 10:00-10:50", "SUN 10:49-11:40"));
    }

    @Test @DisplayName("TC-R4-05 R4.2 BVA: a one-minute gap does not conflict")
    void oneMinuteGapDoesNotConflict() {
        assertFalse(overlap("SUN 10:00-10:50", "SUN 10:51-11:40"));
    }

    @Test @DisplayName("TC-R4-06 R4.2 EP: identical sessions conflict")
    void identicalSessionsConflict() {
        assertTrue(overlap("WED 10:00-11:20", "WED 10:00-11:20"));
    }

    @Test @DisplayName("TC-R4-07 R4.2 EP: one session fully inside another conflicts")
    void containedSessionConflicts() {
        assertTrue(overlap("SUN 08:00-12:00", "SUN 09:00-10:00"));
    }

    @Test @DisplayName("TC-R4-08 R4.2 EP: far-apart sessions on the same day do not conflict")
    void disjointSessionsDoNotConflict() {
        assertFalse(overlap("THU 08:00-09:20", "THU 12:00-13:20"));
    }

    @Test @DisplayName("TC-R4-09 R4.1 system: IS1382-01 then IS1341-01 (touch at 10:50) are both accepted")
    void touchingSectionsCanBothBeRegisteredInSystem() {
        reg.register("440102", "IS1382-01");
        assertTrue(reg.register("440102", "IS1341-01").success);
    }

    @Test @DisplayName("TC-R4-10 R4.1 system: a genuinely clashing section is refused with the timetable rule")
    void clashingSectionIsRefusedWithTimetableRule() {
        reg.register("440102", "IS1489-01");
        assertEquals("R4-TIME-CONFLICT", reg.register("440102", "IS1476-02").ruleCode);
    }

    @Test @DisplayName("TC-R4-11 R4.1: a clash on any one of several meeting slots is detected")
    void clashOnOneOfSeveralSlotsIsDetected() {
        java.util.List<MeetingTime> booked = java.util.List.of(
                MeetingTime.parse("SUN 08:00-09:20"), MeetingTime.parse("TUE 08:00-09:20"));
        java.util.List<MeetingTime> proposed = java.util.List.of(
                MeetingTime.parse("MON 08:00-09:20"), MeetingTime.parse("TUE 09:00-10:00"));
        assertTrue(RegistrationRules.hasTimeConflict(booked, proposed));
    }

    // ===================== R5 - registration windows =====================

    @Test @DisplayName("TC-R5-01 R5.1 BVA: add is open on the first day of term")
    void addOpenOnFirstDay() {
        reg.today = reg.term.startDate;
        assertTrue(reg.term.isAddOpen(reg.today));
    }

    @Test @DisplayName("TC-R5-02 R5.1 BVA: add is closed the day before term starts")
    void addClosedDayBeforeStart() {
        assertFalse(reg.term.isAddOpen(reg.term.startDate.minusDays(1)));
    }

    @Test @DisplayName("TC-R5-03 R5.1 BVA: add is open on the add deadline itself")
    void addOpenOnDeadline() {
        assertTrue(reg.term.isAddOpen(reg.term.addDeadline));
    }

    @Test @DisplayName("TC-R5-04 R5.1 BVA: add is closed the day after the add deadline")
    void addClosedDayAfterDeadline() {
        assertFalse(reg.term.isAddOpen(reg.term.addDeadline.plusDays(1)));
    }

    @Test @DisplayName("TC-R5-05 R5.2 BVA: drop is open on the drop deadline itself")
    void dropOpenOnDeadline() {
        assertTrue(reg.term.isDropOpen(reg.term.dropDeadline));
    }

    @Test @DisplayName("TC-R5-06 R5.2 BVA: drop is closed the day after the drop deadline")
    void dropClosedDayAfterDeadline() {
        assertFalse(reg.term.isDropOpen(reg.term.dropDeadline.plusDays(1)));
    }

    @Test @DisplayName("TC-R5-07 R5.2 BVA: drop is closed the day before term starts")
    void dropClosedDayBeforeStart() {
        assertFalse(reg.term.isDropOpen(reg.term.startDate.minusDays(1)));
    }

    @Test @DisplayName("TC-R5-08 R5.2 / Definitions: a term spanning two calendar years keeps drop open in December")
    void dropOpenMidTermAcrossYearBoundary() {
        Term t = new Term("Second Semester", LocalDate.of(2026, 11, 1), LocalDate.of(2026, 11, 10),
                LocalDate.of(2027, 1, 15));
        assertTrue(t.isDropOpen(LocalDate.of(2026, 12, 20)));
    }

    @Test @DisplayName("TC-R5-09 R5.2: a two-year term still closes the day after its drop deadline")
    void dropClosedAfterDeadlineAcrossYearBoundary() {
        Term t = new Term("Second Semester", LocalDate.of(2026, 11, 1), LocalDate.of(2026, 11, 10),
                LocalDate.of(2027, 1, 15));
        assertFalse(t.isDropOpen(LocalDate.of(2027, 1, 16)));
    }

    @Test @DisplayName("TC-R5-10 R5.1 system: registering after the add deadline is refused with the window rule")
    void registrationAfterAddDeadlineIsRefused() {
        reg.today = reg.term.addDeadline.plusDays(1);
        assertEquals("R5-ADD-WINDOW", reg.register("440102", "IS1476-01").ruleCode);
    }

    // ===================== R6 - repeating a course =====================

    @Test @DisplayName("TC-R6-01 R6.1 BVA: a course passed with B may not be repeated")
    void passedWithBIsBlocked() {
        assertTrue(RegistrationRules.isRepeatBlocked(TestData.plainStudent(3, 60, "IS1235:B"), "IS1235"));
    }

    @Test @DisplayName("TC-R6-02 R6.1 BVA: a course passed with C (the threshold) may not be repeated")
    void passedWithCIsBlocked() {
        assertTrue(RegistrationRules.isRepeatBlocked(TestData.plainStudent(3, 60, "IS1235:C"), "IS1235"));
    }

    @Test @DisplayName("TC-R6-03 R6.1 BVA: a course passed with C+ (better than C) may not be repeated")
    void passedWithCPlusIsBlocked() {
        assertTrue(RegistrationRules.isRepeatBlocked(TestData.plainStudent(3, 60, "IS1235:C+"), "IS1235"));
    }

    @Test @DisplayName("TC-R6-04 R6.2 BVA: a course passed with D+ may be repeated")
    void passedWithDPlusMayBeRepeated() {
        assertFalse(RegistrationRules.isRepeatBlocked(TestData.plainStudent(3, 60, "IS1235:D+"), "IS1235"));
    }

    @Test @DisplayName("TC-R6-05 R6.2 BVA: a course passed with D may be repeated")
    void passedWithDMayBeRepeated() {
        assertFalse(RegistrationRules.isRepeatBlocked(TestData.plainStudent(3, 60, "IS1235:D"), "IS1235"));
    }

    @Test @DisplayName("TC-R6-06 R6.1 EP: a course never taken is not blocked")
    void neverTakenIsNotBlocked() {
        assertFalse(RegistrationRules.isRepeatBlocked(TestData.plainStudent(3, 60), "IS1235"));
    }

    @Test @DisplayName("TC-R6-07 R6.1 BVA: A+ is C-or-better and blocked")
    void passedWithAPlusIsBlocked() {
        assertTrue(RegistrationRules.isRepeatBlocked(TestData.plainStudent(3, 60, "IS1235:A+"), "IS1235"));
    }

    @Test @DisplayName("TC-R6-08 R6.1 system: Nawaf (IS1341 passed with C+) is refused IS1341-01 as a repeat")
    void systemRefusesRepeatOfCPlusCourse() {
        assertEquals("R6-REPEAT", reg.register("440101", "IS1341-01").ruleCode);
    }

    @Test @DisplayName("TC-R6-09 R6.2 system: Turki (IS1200 passed with D) may register in IS1200 again")
    void systemAllowsRepeatOfDCourse() {
        reg.sections.put("IS1200-01", new Section("IS1200-01", "IS1200", 30,
                new java.util.ArrayList<>(java.util.List.of(MeetingTime.parse("SUN 08:00-08:50"))), 0));
        assertTrue(reg.register("440103", "IS1200-01").success);
    }

    // ===================== R7 - duplicate registration =====================

    @Test @DisplayName("TC-R7-01 R7.2 system: registering twice in the same section is refused")
    void sameSectionTwiceIsRefused() {
        reg.register("440102", "IS1476-01");
        assertFalse(reg.register("440102", "IS1476-01").success);
    }

    @Test @DisplayName("TC-R7-02 R7.1 system: two sections of the same course are refused (no time clash)")
    void twoSectionsOfSameCourseAreRefused() {
        reg.register("440102", "IS1476-01");
        assertFalse(reg.register("440102", "IS1476-02").success);
    }

    @Test @DisplayName("TC-R7-03 R7.1 system: the refused second section does not enter the schedule")
    void refusedSecondSectionStaysOffSchedule() {
        reg.register("440102", "IS1476-01");
        reg.register("440102", "IS1476-02");
        assertEquals(1, reg.sectionIdsFor("440102").size());
    }

    // ===================== Section 5 - rule order, N1 - messages =====================

    @Test @DisplayName("TC-ORD-01 Spec s5: when R1 and R4 are both broken, the credit-limit rule (earlier) is reported")
    void creditRuleReportedBeforeTimetableRule() {
        TestData.addFillers(reg, 10);
        TestData.addClashingFourCreditSection(reg);
        TestData.addStudent(reg, "700005", 1.75, 70);
        reg.register("700005", TestData.filler(1));
        reg.register("700005", TestData.filler(2));
        reg.register("700005", TestData.filler(3));       // 9 credits, limit 12
        // XT40-01: 4 credits (13 > 12) AND clashes with filler 1
        assertEquals("R1-CREDIT-LIMIT", reg.register("700005", "XT40-01").ruleCode);
    }

    @Test @DisplayName("TC-N1-01 N1: a prerequisite refusal message names the missing prerequisite")
    void prerequisiteMessageNamesMissingCourse() {
        RegistrationResult r = reg.register("440105", "IS1474-01");
        assertTrue(r.message.contains("IS1220"));
    }

    @Test @DisplayName("TC-N1-02 N1: a capacity refusal message mentions the section is full")
    void capacityMessageSaysFull() {
        reg.register("440102", "IS1476-02");
        assertTrue(reg.register("440104", "IS1476-02").message.toLowerCase().contains("full"));
    }

    @Test @DisplayName("TC-N1-03 N1: a repeat refusal message names the course and the grade")
    void repeatMessageNamesCourseAndGrade() {
        RegistrationResult r = reg.register("440101", "IS1337-01");   // Nawaf passed IS1337 with B
        assertTrue(r.message.contains("IS1337") && r.message.contains("B"));
    }

    @Test @DisplayName("TC-N1-04 N1: a duplicate-section refusal tells the student they are already registered")
    void duplicateMessageSaysAlreadyRegistered() {
        reg.register("440102", "IS1476-01");
        assertTrue(reg.register("440102", "IS1476-01").message.toLowerCase().contains("already registered"));
    }
}
