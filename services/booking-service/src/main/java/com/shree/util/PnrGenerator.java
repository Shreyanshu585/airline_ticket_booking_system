package com.shree.util;

import com.shree.Repository.BookingRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.security.SecureRandom;

/** 6-character PNR, uppercase letters + digits, excluding visually
 * confusable characters (0/O, 1/I) since PNRs are often read aloud or
 * typed from a printed boarding pass. */
@Component
@RequiredArgsConstructor
public class PnrGenerator {

    private static final String ALPHABET = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
    private static final int LENGTH = 6;
    private static final int MAX_ATTEMPTS = 10;

    private final SecureRandom random = new SecureRandom();
    private final BookingRepository bookingRepository;

    public String generate() throws Exception {
        for (int attempt = 0; attempt < MAX_ATTEMPTS; attempt++) {
            String candidate = randomCode();
            if (!bookingRepository.existsByPnr(candidate)) {
                return candidate;
            }
        }
        throw new Exception("Failed to generate a unique PNR after " + MAX_ATTEMPTS + " attempts");
    }

    private String randomCode() {
        StringBuilder sb = new StringBuilder(LENGTH);
        for (int i = 0; i < LENGTH; i++) {
            sb.append(ALPHABET.charAt(random.nextInt(ALPHABET.length())));
        }
        return sb.toString();
    }
}
