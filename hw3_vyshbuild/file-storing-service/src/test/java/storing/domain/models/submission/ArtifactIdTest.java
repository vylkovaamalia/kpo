package storing.domain.models.submission;

import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class ArtifactIdTest {

    @Test
    void shouldGenerateArtifactId() {
        ArtifactId id = ArtifactId.generate();

        assertNotNull(id.value());
    }

    @Test
    void shouldRejectNullValue() {
        assertThrows(NullPointerException.class,
                () -> new ArtifactId(null));
    }

    @Test
    void shouldBeEqualWhenValuesAreEqual() {
        UUID value = UUID.randomUUID();

        ArtifactId first = new ArtifactId(value);
        ArtifactId second = new ArtifactId(value);

        assertEquals(first, second);
    }
}
