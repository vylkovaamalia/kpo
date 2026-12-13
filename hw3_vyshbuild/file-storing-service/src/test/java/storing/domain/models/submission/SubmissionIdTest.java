package storing.domain.models.submission;

import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class SubmissionIdTest {

    @Test
    void shouldGenerateSubmissionId() {
        SubmissionId id = SubmissionId.generate();

        assertNotNull(id.value());
    }

    @Test
    void shouldRejectNullValue() {
        assertThrows(NullPointerException.class,
                () -> new SubmissionId(null));
    }

    @Test
    void shouldBeEqualWhenValuesAreEqual() {
        UUID value = UUID.randomUUID();

        SubmissionId first = new SubmissionId(value);
        SubmissionId second = new SubmissionId(value);

        assertEquals(first, second);
    }
}
