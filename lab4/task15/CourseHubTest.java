package lab4.task15;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.io.IOException;
import java.io.Reader;
import java.io.StringReader;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class CourseHubTest {
    private final CourseHub hub = new CourseHub();
    private final PublicApi api = new PublicApi(hub);
    private final String javaCourse = "JAVA-101;OPEN;1;-\n";

    @Test
    void importsTwoCourses() {
        assertEquals(new Success<>(2), api.importCourses(new StringReader(javaCourse + "SQL-101;OPEN;2;-\n")));
        assertEquals(new Success<>(new Enrollment("anna", "SQL-101")), api.enroll(application("anna", "SQL-101")));
    }

    @Test
    void emptyFileImportsZeroCourses() {
        assertEquals(new Success<>(0), api.importCourses(new StringReader("")));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "JAVA-101", "java;OPEN;2;-", "JAVA-101;OPEN;2;bad",
        "JAVA-101;DRAFT;2;-", "JAVA-101;OPEN;-1;-", "JAVA-101;OPEN;many;-", "JAVA-101;OPEN;9999999999;-"})
    void invalidRecordReturnsStableCode(String text) {
        assertEquals(new Failure<>(ErrorCode.INVALID_COURSE_DATA), api.importCourses(new StringReader(text + "\n")));
    }

    @Test
    void numericErrorKeepsCauseAndLine() {
        InvalidCourse error = assertThrows(InvalidCourse.class,
            () -> hub.importCourses(new StringReader(javaCourse + "SQL-101;OPEN;many;-\n")));
        assertInstanceOf(NumberFormatException.class, error.getCause());
        assertEquals(2, error.line());
    }

    @Test
    void invalidStatusKeepsCause() {
        InvalidCourse error = assertThrows(InvalidCourse.class,
            () -> hub.importCourses(new StringReader("JAVA-101;UNKNOWN;1;-\n")));
        assertInstanceOf(IllegalArgumentException.class, error.getCause());
    }

    @Test
    void duplicateInBatchRejectsWholeBatch() {
        assertEquals(new Failure<>(ErrorCode.INVALID_COURSE_DATA), api.importCourses(new StringReader(javaCourse + javaCourse)));
        assertEquals(new Failure<>(ErrorCode.COURSE_NOT_FOUND), api.enroll(application("anna", "JAVA-101")));
    }

    @Test
    void duplicateAgainstCatalogDoesNotOverwriteCourse() {
        api.importCourses(new StringReader(javaCourse));
        assertEquals(new Failure<>(ErrorCode.INVALID_COURSE_DATA),
            api.importCourses(new StringReader("JAVA-101;CLOSED;0;-\n")));
        assertEquals(new Success<>(new Enrollment("anna", "JAVA-101")), api.enroll(application("anna", "JAVA-101")));
    }

    @Test
    void badRecordDoesNotPublishEarlierRecords() {
        api.importCourses(new StringReader(javaCourse + "bad\n"));
        assertEquals(new Failure<>(ErrorCode.COURSE_NOT_FOUND), api.enroll(application("anna", "JAVA-101")));
    }

    @Test
    void successfulImportClosesReader() {
        ExampleReader reader = new ExampleReader(javaCourse);
        assertEquals(new Success<>(1), api.importCourses(reader));
        assertEquals(1, reader.closeCalls);
    }

    @Test
    void invalidRecordClosesReader() {
        ExampleReader reader = new ExampleReader("bad\n");
        assertEquals(new Failure<>(ErrorCode.INVALID_COURSE_DATA), api.importCourses(reader));
        assertEquals(1, reader.closeCalls);
    }

    @Test
    void readFailureReturnsInfrastructureCode() {
        ExampleReader reader = new ExampleReader(javaCourse);
        reader.readFailure = new IOException("Сбой чтения");
        assertEquals(new Failure<>(ErrorCode.IMPORT_UNAVAILABLE), api.importCourses(reader));
        assertEquals(1, reader.closeCalls);
    }

    @Test
    void readFailureKeepsItsCause() {
        ExampleReader reader = new ExampleReader(javaCourse);
        reader.readFailure = new IOException("Сбой чтения");
        ImportUnavailable error = assertThrows(ImportUnavailable.class, () -> hub.importCourses(reader));
        assertSame(reader.readFailure, error.getCause());
    }

    @Test
    void closeFailureReturnsInfrastructureCodeAndPreventsPublication() {
        ExampleReader reader = new ExampleReader(javaCourse);
        reader.closeFailure = new IOException("Сбой закрытия");
        assertEquals(new Failure<>(ErrorCode.IMPORT_UNAVAILABLE), api.importCourses(reader));
        assertEquals(new Failure<>(ErrorCode.COURSE_NOT_FOUND), api.enroll(application("anna", "JAVA-101")));
    }

    @Test
    void closeFailureIsSuppressedWhenValidationAlreadyFailed() {
        ExampleReader reader = new ExampleReader("bad\n");
        reader.closeFailure = new IOException("Сбой закрытия");
        InvalidCourse error = assertThrows(InvalidCourse.class, () -> hub.importCourses(reader));
        assertArrayEquals(new Throwable[]{reader.closeFailure}, error.getSuppressed());
    }

    @Test
    void closeFailureIsSuppressedOnOriginalReadCause() {
        ExampleReader reader = new ExampleReader(javaCourse);
        reader.readFailure = new IOException("Сбой чтения");
        reader.closeFailure = new IOException("Сбой закрытия");
        ImportUnavailable error = assertThrows(ImportUnavailable.class, () -> hub.importCourses(reader));
        assertSame(reader.readFailure, error.getCause());
        assertArrayEquals(new Throwable[]{reader.closeFailure}, error.getCause().getSuppressed());
    }

    @Test
    void programmingErrorEscapesApiAndReaderCloses() {
        ExampleReader reader = new ExampleReader(javaCourse);
        reader.programmingError = new IllegalStateException("Ошибка в реализации Reader");
        assertSame(reader.programmingError, assertThrows(IllegalStateException.class, () -> api.importCourses(reader)));
        assertEquals(1, reader.closeCalls);
    }

    @Test
    void nullReaderIsProgrammingError() {
        assertThrows(NullPointerException.class, () -> api.importCourses(null));
    }

    @Test
    void nullApplicationIsProgrammingError() {
        assertThrows(NullPointerException.class, () -> api.enroll(null));
    }

    @Test
    void blankStudentReturnsInvalidApplication() {
        assertEquals(new Failure<>(ErrorCode.INVALID_APPLICATION), api.enroll(application(" ", "JAVA-101")));
    }

    @Test
    void unknownCourseReturnsStableCode() {
        assertEquals(new Failure<>(ErrorCode.COURSE_NOT_FOUND), api.enroll(application("anna", "JAVA-101")));
    }

    @Test
    void closedCourseRefusesEnrollment() {
        api.importCourses(new StringReader("JAVA-101;CLOSED;0;-\n"));
        assertEquals(new Failure<>(ErrorCode.COURSE_CLOSED), api.enroll(application("anna", "JAVA-101")));
    }

    @Test
    void successfulEnrollmentTakesLastSeat() {
        api.importCourses(new StringReader(javaCourse));
        assertEquals(new Success<>(new Enrollment("anna", "JAVA-101")), api.enroll(application("anna", "JAVA-101")));
        assertEquals(new Failure<>(ErrorCode.NO_SEATS), api.enroll(application("ivan", "JAVA-101")));
    }

    @Test
    void duplicateEnrollmentIsReportedEvenWhenCourseIsFull() {
        api.importCourses(new StringReader(javaCourse));
        Application request = application("anna", "JAVA-101");
        api.enroll(request);
        assertEquals(new Failure<>(ErrorCode.ALREADY_APPLIED), api.enroll(request));
    }

    @Test
    void missingPrerequisiteDoesNotTakeSeat() {
        api.importCourses(new StringReader("JAVA-101;OPEN;1;JAVA-100\n"));
        assertEquals(new Failure<>(ErrorCode.PREREQUISITE_REQUIRED), api.enroll(application("anna", "JAVA-101")));
        Application eligible = new Application("anna", "JAVA-101", Set.of("JAVA-100"));
        assertEquals(new Success<>(new Enrollment("anna", "JAVA-101")), api.enroll(eligible));
    }

    private Application application(String student, String course) {
        return new Application(student, course, Set.of());
    }

    private static class ExampleReader extends Reader {
        private final StringReader source;
        private IOException readFailure;
        private IOException closeFailure;
        private IllegalStateException programmingError;
        private int closeCalls;

        ExampleReader(String text) {
            source = new StringReader(text);
        }

        public int read(char[] buffer, int offset, int length) throws IOException {
            if (programmingError != null) {
                throw programmingError;
            }
            if (readFailure != null) {
                throw readFailure;
            }
            return source.read(buffer, offset, length);
        }

        public void close() throws IOException {
            closeCalls++;
            source.close();
            if (closeFailure != null) {
                throw closeFailure;
            }
        }
    }
}
