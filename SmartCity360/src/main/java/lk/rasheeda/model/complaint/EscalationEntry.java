package lk.rasheeda.model.complaint;

import java.time.LocalDateTime;

public record EscalationEntry(

        LocalDateTime timestamp,
        String handler,
        String action,
        String message

) {}