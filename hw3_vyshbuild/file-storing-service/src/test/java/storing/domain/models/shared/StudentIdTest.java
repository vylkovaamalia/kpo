package storing.domain.models.shared;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

class StudentIdTest {

    @Test
    void shouldCreateStudentIdWithValidValue() {
        String value = "student-42";

        StudentId studentId = new StudentId(value);

        assertEquals(value, studentId.value());
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "   ", "\t", "\n"})
    void shouldRejectInvalidStudentId(String value) {
        assertThrows(IllegalArgumentException.class,
                () -> new StudentId(value));
    }

    @Test
    void shouldBeEqualWhenValuesAreEqual() {
        StudentId first = new StudentId("student-42");
        StudentId second = new StudentId("student-42");

        assertEquals(first, second);
    }
}
