package it.workflowmanager.config;

import java.io.IOException;
import java.time.LocalDateTime;

import jakarta.servlet.http.HttpServletResponse;

// I filtri rispondono prima che la richiesta raggiunga il controller.
final class SecurityErrorResponse {

    private SecurityErrorResponse() {
    }

    static void unauthorized(HttpServletResponse response) throws IOException {
        write(response, HttpServletResponse.SC_UNAUTHORIZED, "Unauthorized",
                "Autenticazione richiesta o token non valido.");
    }

    static void forbidden(HttpServletResponse response) throws IOException {
        write(response, HttpServletResponse.SC_FORBIDDEN, "Forbidden",
                "Non hai i permessi per questa operazione.");
    }

    private static void write(HttpServletResponse response, int status,
            String error, String message) throws IOException {
        response.setStatus(status);
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        // Solo messaggi fissi, senza dati della richiesta o dettagli delle eccezioni.
        response.getWriter().write("""
                {"status":%d,"error":"%s","message":"%s","timestamp":"%s"}
                """.formatted(status, error, message, LocalDateTime.now()));
    }
}
