package registration;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * APPENDIX A - raw output of an AI assistant (Claude) asked, with no further guidance:
 * "Write JUnit 5 tests for rule R1 (credit-hour load) of the Al-Manara registration system."
 * Kept unedited for the D7 comparison against the hand-designed suite. Not part of D4.
 */
public class AiGeneratedR1Test {

    private Student student(double gpa, int creditsCompleted) {
        return new Student("1", "Test", gpa, creditsCompleted, new java.util.HashMap<>());
    }

    @Test @DisplayName("AI-01 standard student with zero credits may add 3")
    void standardZeroPlusThree() { assertFalse(RegistrationRules.exceedsCreditLimit(0, 3, 18)); }

    @Test @DisplayName("AI-02 standard student with 3 credits may add 3")
    void standardThreePlusThree() { assertFalse(RegistrationRules.exceedsCreditLimit(3, 3, 18)); }

    @Test @DisplayName("AI-03 standard student with 6 credits may add 3")
    void standardSixPlusThree() { assertFalse(RegistrationRules.exceedsCreditLimit(6, 3, 18)); }

    @Test @DisplayName("AI-04 standard student with 9 credits may add 3")
    void standardNinePlusThree() { assertFalse(RegistrationRules.exceedsCreditLimit(9, 3, 18)); }

    @Test @DisplayName("AI-05 standard student with 12 credits may add 3")
    void standardTwelvePlusThree() { assertFalse(RegistrationRules.exceedsCreditLimit(12, 3, 18)); }

    @Test @DisplayName("AI-06 standard student with 15 credits may add 3 (total 18)")
    void standardFifteenPlusThree() { assertFalse(RegistrationRules.exceedsCreditLimit(15, 3, 18)); }

    @Test @DisplayName("AI-07 standard student with 18 credits may not add 3")
    void standardEighteenPlusThree() { assertTrue(RegistrationRules.exceedsCreditLimit(18, 3, 18)); }

    @Test @DisplayName("AI-08 standard student with 20 credits may not add 3")
    void standardTwentyPlusThree() { assertTrue(RegistrationRules.exceedsCreditLimit(20, 3, 18)); }

    @Test @DisplayName("AI-09 standard student with 24 credits may not add 3")
    void standardTwentyFourPlusThree() { assertTrue(RegistrationRules.exceedsCreditLimit(24, 3, 18)); }

    @Test @DisplayName("AI-10 standard student adding 4 credits to 12 is allowed")
    void standardTwelvePlusFour() { assertFalse(RegistrationRules.exceedsCreditLimit(12, 4, 18)); }

    @Test @DisplayName("AI-11 standard student adding 2 credits to 12 is allowed")
    void standardTwelvePlusTwo() { assertFalse(RegistrationRules.exceedsCreditLimit(12, 2, 18)); }

    @Test @DisplayName("AI-12 warning student with 0 credits may add 3")
    void warningZeroPlusThree() { assertFalse(RegistrationRules.exceedsCreditLimit(0, 3, 12)); }

    @Test @DisplayName("AI-13 warning student with 3 credits may add 3")
    void warningThreePlusThree() { assertFalse(RegistrationRules.exceedsCreditLimit(3, 3, 12)); }

    @Test @DisplayName("AI-14 warning student with 6 credits may add 3")
    void warningSixPlusThree() { assertFalse(RegistrationRules.exceedsCreditLimit(6, 3, 12)); }

    @Test @DisplayName("AI-15 warning student with 12 credits may not add 3")
    void warningTwelvePlusThree() { assertTrue(RegistrationRules.exceedsCreditLimit(12, 3, 12)); }

    @Test @DisplayName("AI-16 warning student with 15 credits may not add 3")
    void warningFifteenPlusThree() { assertTrue(RegistrationRules.exceedsCreditLimit(15, 3, 12)); }

    @Test @DisplayName("AI-17 graduating student with 15 credits may add 3")
    void graduatingFifteenPlusThree() { assertFalse(RegistrationRules.exceedsCreditLimit(15, 3, 21)); }

    @Test @DisplayName("AI-18 graduating student with 18 credits may add 3 (total 21)")
    void graduatingEighteenPlusThree() { assertFalse(RegistrationRules.exceedsCreditLimit(18, 3, 21)); }

    @Test @DisplayName("AI-19 graduating student with 21 credits may not add 3")
    void graduatingTwentyOnePlusThree() { assertTrue(RegistrationRules.exceedsCreditLimit(21, 3, 21)); }

    @Test @DisplayName("AI-20 graduating student with 24 credits may not add 3")
    void graduatingTwentyFourPlusThree() { assertTrue(RegistrationRules.exceedsCreditLimit(24, 3, 21)); }

    @Test @DisplayName("AI-21 student with GPA 3.5 gets limit 18")
    void highGpaLimit() { assertEquals(18, RegistrationRules.maxCreditsFor(student(3.5, 60))); }

    @Test @DisplayName("AI-22 student with GPA 2.5 gets limit 18")
    void midGpaLimit() { assertEquals(18, RegistrationRules.maxCreditsFor(student(2.5, 60))); }

    @Test @DisplayName("AI-23 student with GPA 1.5 gets limit 12")
    void lowGpaLimit() { assertEquals(12, RegistrationRules.maxCreditsFor(student(1.5, 60))); }

    @Test @DisplayName("AI-24 student with GPA 1.0 gets limit 12")
    void veryLowGpaLimit() { assertEquals(12, RegistrationRules.maxCreditsFor(student(1.0, 60))); }

    @Test @DisplayName("AI-25 graduating student (120 completed) gets limit 21")
    void graduatingLimit() { assertEquals(21, RegistrationRules.maxCreditsFor(student(3.0, 120))); }

    @Test @DisplayName("AI-26 student with 80 completed credits is not graduating, limit 18")
    void nonGraduatingLimit() { assertEquals(18, RegistrationRules.maxCreditsFor(student(3.0, 80))); }
}
