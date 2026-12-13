
package vn.iotstar.services;

public interface EmailService {

    void sendOtp(String email, String otp, String subject);

}
