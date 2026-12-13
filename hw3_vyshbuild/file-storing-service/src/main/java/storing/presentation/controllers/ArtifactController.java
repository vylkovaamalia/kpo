package storing.presentation.controllers;

import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import storing.application.dto.ArtifactDto;
import storing.application.services.GetArtifactService;

import java.nio.charset.StandardCharsets;
import java.util.UUID;

@RestController
@RequestMapping("/artifacts")
public class ArtifactController {

    private final GetArtifactService getArtifactService;

    public ArtifactController(GetArtifactService getArtifactService) {
        this.getArtifactService = getArtifactService;
    }

    @GetMapping("/{id}")
    public ResponseEntity<byte[]> download(
            @PathVariable("id") UUID id) {

        ArtifactDto artifact = getArtifactService.execute(id);

        ContentDisposition disposition = ContentDisposition
                .attachment()
                .filename(artifact.originalName(), StandardCharsets.UTF_8)
                .build();

        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .contentLength(artifact.content().length)
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        disposition.toString())
                .body(artifact.content());
    }
}
