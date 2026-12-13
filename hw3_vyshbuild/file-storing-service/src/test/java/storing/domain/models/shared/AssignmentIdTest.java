package storing.domain.models.shared;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

class AssignmentIdTest {

    @Test
    void shouldCreateAssignmentIdWithValidValue() {
        String value = "hw-3";

        AssignmentId assignmentId = new AssignmentId(value);

        assertEquals(value, assignmentId.value());
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "   ", "\t", "\n"})
    void shouldRejectInvalidAssignmentId(String value) {
        assertThrows(IllegalArgumentException.class,
                () -> new AssignmentId(value));
    }

    @Test
    void shouldBeEqualWhenValuesAreEqual() {
        AssignmentId first = new AssignmentId("hw-3");
        AssignmentId second = new AssignmentId("hw-3");

        assertEquals(first, second);
    }
}
