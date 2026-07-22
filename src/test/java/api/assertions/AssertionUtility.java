package api.assertions;

import org.testng.Assert;
import org.testng.asserts.SoftAssert;

public final class AssertionUtility {

    private AssertionUtility() {
    }

    public static void assertEquals(Object actual, Object expected, String message) {
        Assert.assertEquals(actual, expected, message);
    }

    public static void assertNotNull(Object value, String message) {
        Assert.assertNotNull(value, message);
    }

    public static void assertNull(Object value, String message) {
        Assert.assertNull(value, message);
    }

    public static void assertTrue(boolean condition, String message) {
        Assert.assertTrue(condition, message);
    }

    public static void assertFalse(boolean condition, String message) {
        Assert.assertFalse(condition, message);
    }

    public static void softAssertEquals(Object actual, Object expected, String message) {
        SoftAssert softAssert = SoftAssertManager.getSoftAssert();
        softAssert.assertEquals(actual, expected, message);
    }

    public static void softAssertNotNull(Object value, String message) {
        SoftAssert softAssert = SoftAssertManager.getSoftAssert();
        softAssert.assertNotNull(value, message);
    }

    public static void softAssertTrue(boolean condition, String message) {
        SoftAssert softAssert = SoftAssertManager.getSoftAssert();
        softAssert.assertTrue(condition, message);
    }
}
