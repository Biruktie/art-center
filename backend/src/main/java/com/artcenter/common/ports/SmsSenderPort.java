package com.artcenter.common.ports;

/**
 * Abstraction over SMS OTP delivery (ART-15: console adapter locally, AfroMessage in live demo).
 */
public interface SmsSenderPort {

    void sendOtp(String phoneNumber, String otpCode);
}
