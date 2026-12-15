package app.util;

import java.util.Locale;
import java.util.regex.Pattern;

import org.springframework.web.multipart.MultipartFile;

public class KycValidationUtil {

    private static final String AADHAAR_PATTERN =
            "^[0-9]{12}$";

    private static final String PAN_PATTERN =
            "^[A-Z]{5}[0-9]{4}[A-Z]$";

    // Valid PAN taxpayer categories
    private static final String VALID_PAN_CATEGORIES =
            "PCHFABTLJG";

    // Aadhaar validation
    public static boolean isValidAadhaar(String aadhaarNumber) {

        return aadhaarNumber != null
                && Pattern.matches(
                        AADHAAR_PATTERN,
                        aadhaarNumber.trim()
                );
    }

    // PAN validation for all vendors
    public static boolean isValidPan(
            String panNumber, String panName) {

        if (panNumber == null || panName == null
                || panNumber.trim().isEmpty()
                || panName.trim().isEmpty()) {

            return false;
        }

        // Convert PAN to uppercase
        panNumber = panNumber.trim().toUpperCase(Locale.ROOT);

        // 1. Validate PAN format
        if (!Pattern.matches(PAN_PATTERN, panNumber)) {
            return false;
        }

        // 2. Validate fourth character (PAN category)
        char category = panNumber.charAt(3);

        if (VALID_PAN_CATEGORIES.indexOf(category) == -1) {
            return false;
        }

        // 3. First three characters: alphabets
        // 4. Fifth character: alphabet
        // 5. Sixth to ninth characters: numbers
        // 6. Tenth character: alphabet
        // Already validated by PAN_PATTERN.

        // Name is required, but actual PAN-name matching
        // requires authorized PAN verification.
        return true;
    }

    public static boolean isValidFile(MultipartFile file) {

        if (file == null || file.isEmpty()) {
            return false;
        }
        
        
        
        String contentType = file.getContentType();

        return "application/pdf".equalsIgnoreCase(contentType)
                || "image/jpeg".equalsIgnoreCase(contentType)
                || "image/png".equalsIgnoreCase(contentType);
        
        
    }
}

