package com.artcenter.common.ports;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * Local/console SMS adapter for development without live SMS provider credentials.
 */
@Component
public class ConsoleSmsSenderAdapter implements SmsSenderPort {

    private static final Logger log = LoggerFactory.getLogger(ConsoleSmsSenderAdapter.class);

    @Override
    public void sendOtp(String phoneNumber, String otpCode) {
        String masked = phoneNumber.length() > 4
                ? "***" + phoneNumber.substring(phoneNumber.length() - 4)
                : "***";
        log.info("[DEV SMS OTP] target={} code={}", masked, otpCode);
    }
}
