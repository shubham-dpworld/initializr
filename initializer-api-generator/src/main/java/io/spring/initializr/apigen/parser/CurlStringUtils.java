package io.spring.initializr.apigen.parser;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * Utility class to normalize cURL strings coming from UI
 */
@Component
@Slf4j
public class CurlStringUtils {

    public String normalizeCurlFromUI(String curlCommand) {
        if (curlCommand == null || curlCommand.isEmpty()) {
            return curlCommand;
        }

        log.debug("Original cURL from UI: {}", curlCommand);

        String normalized = curlCommand
                // Remove line continuation "\" (with optional spaces/newlines)
                .replaceAll("\\\\\\s*\\n\\s*", " ")
                // Remove stray "\" before space
                .replaceAll("\\\\\\s+", " ")
                // Remove raw newlines
                .replace("\n", " ")
                .replace("\r", " ")
                // Collapse multi-spaces
                .replaceAll("\\s+", " ")
                .trim();

        // 🔥 CRITICAL FIX:
        // Remove leftover "\" which break body JSON
        normalized = normalized.replace("\\", "");

        log.debug("Normalized cURL final: {}", normalized);
        return normalized;
    }

    public String unescapeJson(String json) {
        if (json == null) {
            return null;
        }
        return json.replace("\\\\\"", "\"");
    }

    public boolean isValidJson(String str) {
        if (str == null || str.isEmpty()) {
            return false;
        }
        str = str.trim();
        return (str.startsWith("{") && str.endsWith("}"))
                || (str.startsWith("[") && str.endsWith("]"));
    }
}
