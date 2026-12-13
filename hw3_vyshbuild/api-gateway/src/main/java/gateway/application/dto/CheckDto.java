package gateway.application.dto;

public record CheckDto(
        String name,
        boolean passed,
        String message
) {}
