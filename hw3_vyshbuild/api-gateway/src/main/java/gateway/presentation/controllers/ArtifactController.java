package gateway.presentation.controllers;

import gateway.application.ports.StoringClient;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import java.nio.charset.StandardCharsets;
import java.util.UUID;

@RestController
public class ArtifactController {
    private final StoringClient store;

    public ArtifactController(StoringClient store) {
        this.store = store;
    }

    @GetMapping("/artifacts/{id}")
    public ResponseEntity<byte[]> download(@PathVariable("id") UUID id) {
        var file = store.download(id);
        var disposition = ContentDisposition.attachment()
                .filename(file.originalName(), StandardCharsets.UTF_8).build();
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, disposition.toString())
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(file.content());
    }
}
