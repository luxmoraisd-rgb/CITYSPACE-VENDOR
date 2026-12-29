
package app.service.impl;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.Optional;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Base64;
import java.nio.charset.StandardCharsets;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import java.util.Collections;

import jakarta.annotation.PostConstruct;

import com.google.api.client.googleapis.auth.oauth2.GoogleIdToken;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdTokenVerifier;
import com.google.api.client.http.javanet.NetHttpTransport;
import com.google.api.client.json.gson.GsonFactory;

import app.dao.VendorAuthDao;
import app.dao.VendorAuthOtpDao;
import app.dao.VendorAuthPasswordResetDao;
import app.dto.request.VendorRegistrationRequest;
import app.dto.request.VendorResetPasswordRequest;
import app.dto.request.VendorLoginRequest;
import app.dto.request.VendorGoogleLoginRequest;
import app.dto.request.VendorOtpVerificationRequest;
import app.dto.request.VendorOtpResendRequest;

import app.dto.response.VendorRegistrationResponse;
import app.dto.response.VendorLoginResponse;
import app.dto.response.VendorProfileResponse;
import app.dto.response.VendorOtpResponse;
import app.dto.response.VendorPasswordResetResponse;
import app.entity.VendorAuth;
import app.entity.VendorAuthOtp;
import app.entity.VendorAuthPasswordReset;
import app.enums.AuthProvider;
import app.enums.VendorRole;
import app.enums.VendorAccountStatus;
import app.enums.VerificationType;

import app.security.JwtTokenProvider;
import app.service.EmailService;
import app.service.VendorAuthService;

@Service
public class VendorAuthServiceImpl implements VendorAuthService {

    private static final Logger logger =
            LoggerFactory.getLogger(VendorAuthServiceImpl.class);

    @Autowired
    private VendorAuthDao vendorAuthDao;

    @Autowired
    private VendorAuthOtpDao vendorAuthOtpDao;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private EmailService emailService;

    @Autowired
    private JwtTokenProvider jwtTokenProvider;
    
    @Autowired
    private VendorAuthPasswordResetDao vendorAuthPasswordResetDao;

    @Autowired
    private ObjectMapper objectMapper;

    @Value("${app.otp.hmac-secret}")
    private String otpHmacSecret;

    @Value("${app.google.client-id}")
    private String googleClientId;
    
    @Value("${app.vendor.password-reset-url}")
    private String passwordResetBaseUrl;
    
   

    private GoogleIdTokenVerifier googleIdTokenVerifier;
    
   
    private final SecureRandom secureRandom = new SecureRandom();

    private final HttpClient httpClient = HttpClient.newHttpClient();
    
    // GOOGLE TOKEN VERIFIER INITIALIZATION
    
    @PostConstruct
    private void initializeGoogleTokenVerifier() {

        googleIdTokenVerifier =
                new GoogleIdTokenVerifier.Builder(
                        new NetHttpTransport(),
                        GsonFactory.getDefaultInstance()
                )
                .setAudience(Collections.singletonList(googleClientId))
                .build();
    }


    // ==========================================
    // VENDOR REGISTRATION
    // ==========================================

    @Override
    @Transactional
    public VendorRegistrationResponse registerVendor(
            VendorRegistrationRequest request) {

        String username = request.getUsername().trim();
        String email = request.getEmail().trim().toLowerCase();
        String mobileNumber = request.getMobileNumber() == null
                ? null
                : request.getMobileNumber().trim();

        if (!request.getPassword().equals(request.getConfirmPassword())) {
            throw new IllegalArgumentException(
                    "Password and confirm password do not match");
        }

        if (vendorAuthDao.existsByUsername(username)) {
            throw new IllegalArgumentException(
                    "Username is already registered");
        }

        if (vendorAuthDao.existsByEmail(email)) {
            throw new IllegalArgumentException(
                    "Email is already registered");
        }

        if (mobileNumber != null && !mobileNumber.isBlank()
                && vendorAuthDao.existsByMobileNumber(mobileNumber)) {
            throw new IllegalArgumentException(
                    "Mobile number is already registered");
        }

        VendorAuth vendor = new VendorAuth();

        vendor.setUsername(username);
        vendor.setEmail(email);
        vendor.setCountryCode(request.getCountryCode());
        vendor.setMobileNumber(mobileNumber);

        vendor.setPassword(
                passwordEncoder.encode(request.getPassword()));

        vendor.setAuthProvider(AuthProvider.LOCAL);
        vendor.setRole(VendorRole.VENDOR);
        vendor.setAccountStatus(
                VendorAccountStatus.PENDING_VERIFICATION);

        vendor.setEmailVerified(false);
        vendor.setMobileVerified(false);
        vendor.setFailedLoginAttempts(0);

        Long databaseId = vendorAuthDao.saveVendor(vendor);

        if (databaseId == null) {
            throw new IllegalStateException(
                    "Unable to register vendor");
        }

        String vendorId = String.format("CSVEN%03d", databaseId);

        int updated = vendorAuthDao.updateVendorId(
                databaseId, vendorId);

        if (updated != 1) {
            throw new IllegalStateException(
                    "Unable to generate vendor ID");
        }

        String verificationId = generateVerificationId();
        String otp = generateOtp();
        String otpHash = hashOtp(otp);

        LocalDateTime now = LocalDateTime.now();
        LocalDateTime expiryTime = now.plusMinutes(5);

        VendorAuthOtp otpEntity = new VendorAuthOtp();

        VendorAuth vendorReference = new VendorAuth();
        vendorReference.setVendorId(vendorId);

        otpEntity.setVendorAuth(vendorReference);
        otpEntity.setVerificationId(verificationId);
        otpEntity.setOtpHash(otpHash);
        otpEntity.setVerificationType(VerificationType.EMAIL);
        otpEntity.setDestination(email);
        otpEntity.setExpiresAt(expiryTime);
        otpEntity.setAttempts(0);
        otpEntity.setMaxAttempts(5);
        otpEntity.setIsConsumed(false);
        otpEntity.setLastSentAt(now);

        int otpSaved = vendorAuthOtpDao.saveOtp(otpEntity);

        if (otpSaved != 1) {
            throw new IllegalStateException(
                    "Unable to create email verification OTP");
        }

        VendorRegistrationResponse response =
                new VendorRegistrationResponse();

        response.setVendorId(vendorId);
        response.setVerificationId(verificationId);
        response.setUsername(username);
        response.setEmail(email);
        response.setAccountStatus(
                VendorAccountStatus.PENDING_VERIFICATION.name());
        response.setEmailVerified(false);
        response.setMessage(
                "Registration successful. Please verify your email.");
        response.setCreatedAt(now);

        sendOtpAfterCommit(email, username, otp, VerificationType.EMAIL, emailSent -> {
            response.setEmailSent(emailSent);
            if (!emailSent) {
                response.setMessage(
                        "Your account was created, but the verification email could not be sent. Please try Resend code.");
            }
        });

        return response;
    }


    // ==========================================
    // EMAIL OTP VERIFICATION
    // ==========================================

    @Override
    @Transactional(noRollbackFor = IllegalArgumentException.class)
    public VendorOtpResponse verifyOtp(
            VendorOtpVerificationRequest request) {

        VendorAuthOtp otpEntity = verifyAndConsumeOtp(
                request, VerificationType.EMAIL);

        String vendorId = otpEntity.getVendorAuth().getVendorId();

        int updated = vendorAuthDao.updateEmailVerification(
                vendorId, true);

        if (updated != 1) {
            throw new IllegalStateException(
                    "Unable to update vendor verification status");
        }

        VendorOtpResponse response = new VendorOtpResponse();

        response.setVerificationId(request.getVerificationId());
        response.setVendorId(vendorId);
        response.setVerificationType(VerificationType.EMAIL.name());
        response.setMessage(
                "Email verified successfully. Your account is now active.");

        return response;
    }

    @Override
    @Transactional(noRollbackFor = IllegalArgumentException.class)
    public VendorLoginResponse verifyLoginOtp(
            VendorOtpVerificationRequest request) {

        VendorAuthOtp otpEntity = verifyAndConsumeOtp(
                request, VerificationType.LOGIN);

        String vendorId = otpEntity.getVendorAuth().getVendorId();
        VendorAuth vendor = vendorAuthDao.findByVendorId(vendorId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Vendor account was not found"));

        if (!vendor.isEmailVerified()
                || vendor.getAccountStatus() != VendorAccountStatus.ACTIVE) {
            throw new IllegalArgumentException(
                    "Your vendor account is not active");
        }

        vendorAuthDao.updateLastLogin(vendorId);
        vendorAuthDao.updateFailedLoginAttempts(vendorId, 0);

        return generateLoginResponse(vendor, "Login successful");
    }

    private VendorAuthOtp verifyAndConsumeOtp(
            VendorOtpVerificationRequest request,
            VerificationType verificationType) {

        VendorAuthOtp otpEntity = vendorAuthOtpDao
                .findByVerificationIdAndType(
                        request.getVerificationId(),
                        verificationType)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Invalid or already used verification request"));

        if (!otpEntity.getExpiresAt().isAfter(LocalDateTime.now())) {
            throw new IllegalArgumentException("OTP has expired");
        }

        if (otpEntity.getAttempts() >= otpEntity.getMaxAttempts()) {
            throw new IllegalArgumentException(
                    "Maximum OTP verification attempts exceeded");
        }

        String enteredOtpHash = hashOtp(request.getOtp());
        boolean validOtp = MessageDigest.isEqual(
                otpEntity.getOtpHash().getBytes(StandardCharsets.UTF_8),
                enteredOtpHash.getBytes(StandardCharsets.UTF_8));

        if (!validOtp) {
            int updated = vendorAuthOtpDao.incrementAttempts(
                    otpEntity.getOtpId());

            if (updated != 1) {
                throw new IllegalArgumentException(
                        "Maximum OTP verification attempts exceeded");
            }

            throw new IllegalArgumentException(
                    "Invalid OTP. Please try again.");
        }

        int consumed = vendorAuthOtpDao.markOtpAsConsumed(
                otpEntity.getOtpId());

        if (consumed != 1) {
            throw new IllegalArgumentException(
                    "OTP is invalid, expired or already used");
        }

        return otpEntity;
    }


    // ==========================================
    // RESEND EMAIL OTP
    // ==========================================

    @Override
    @Transactional
    public VendorOtpResponse resendOtp(
            VendorOtpResendRequest request) {

        VendorAuthOtp existingOtp = vendorAuthOtpDao
                .findByVerificationId(request.getVerificationId())
                .orElseThrow(() -> new IllegalArgumentException(
                        "Invalid verification reference"));

        if (Boolean.TRUE.equals(existingOtp.getIsConsumed())) {
            throw new IllegalArgumentException(
                    "Email is already verified");
        }

        LocalDateTime now = LocalDateTime.now();

        if (existingOtp.getLastSentAt() != null &&
                existingOtp.getLastSentAt().plusSeconds(60).isAfter(now)) {

            throw new IllegalArgumentException(
                    "Please wait before requesting another OTP");
        }

        String otp = generateOtp();
        String otpHash = hashOtp(otp);

        LocalDateTime expiryTime = now.plusMinutes(5);

        int updated = vendorAuthOtpDao.resendOtp(
                request.getVerificationId(),
                otpHash,
                expiryTime,
                5);

        if (updated != 1) {
            throw new IllegalStateException(
                    "Unable to resend OTP");
        }

        String destination = existingOtp.getDestination();
        String username = vendorAuthDao.findByEmail(destination)
                .map(VendorAuth::getUsername)
                .orElse(null);

        VendorOtpResponse response = new VendorOtpResponse();

        response.setVerificationId(request.getVerificationId());
        response.setVerificationType(
                existingOtp.getVerificationType().name());
        response.setExpiresAt(expiryTime);
        response.setResendAvailableAt(now.plusSeconds(60));
        response.setMessage("A new OTP has been sent to your email.");

        sendOtpAfterCommit(
                destination,
                username,
                otp,
                existingOtp.getVerificationType(),
                emailSent -> {
                    response.setEmailSent(emailSent);
                    if (!emailSent) {
                        response.setMessage(
                                "The verification email could not be sent. Please try again later.");
                    }
                });

        return response;
    }


    // ==========================================
    // GENERATE SECURE OTP
    // ==========================================

    private String generateOtp() {

        int otp = 100000 + secureRandom.nextInt(900000);

        return String.valueOf(otp);
    }


    // ==========================================
    // GENERATE VERIFICATION ID
    // ==========================================

    private String generateVerificationId() {

        byte[] randomBytes = new byte[32];

        secureRandom.nextBytes(randomBytes);

        return Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(randomBytes);
    }


    // ==========================================
    // HASH OTP USING HMAC-SHA256
    // ==========================================

    private String hashOtp(String otp) {

        try {

            byte[] secretBytes =
                    Base64.getDecoder().decode(otpHmacSecret);

            SecretKeySpec secretKey = new SecretKeySpec(
                    secretBytes, "HmacSHA256");

            Mac mac = Mac.getInstance("HmacSHA256");

            mac.init(secretKey);

            byte[] hash = mac.doFinal(
                    otp.getBytes(StandardCharsets.UTF_8));

            return Base64.getEncoder().encodeToString(hash);

        } catch (Exception e) {

            throw new IllegalStateException(
                    "Unable to securely process OTP", e);
        }
    }


    // ==========================================
    // SEND EMAIL AFTER TRANSACTION COMMIT
    // ==========================================

    private void sendOtpAfterCommit(
            String email,
            String username,
            String otp,
            VerificationType verificationType,
            java.util.function.Consumer<Boolean> deliveryResult) {

        if (!TransactionSynchronizationManager.isSynchronizationActive()) {
            throw new IllegalStateException(
                    "Transaction synchronization is unavailable");
        }

        TransactionSynchronizationManager.registerSynchronization(
                new TransactionSynchronization() {

                    @Override
                    public void afterCommit() {

                        try {

                            emailService.sendOtpEmail(
                                    email,
                                    otp,
                                    username,
                                    verificationType);

                            logger.info(
                                    "Vendor OTP email sent successfully (type={}).",
                                    verificationType);
                            deliveryResult.accept(true);

                        } catch (Exception e) {

                            logger.error(
                                    "Unable to send vendor OTP email (type={}).",
                                    verificationType,
                                    e);
                            deliveryResult.accept(false);
                        }
                    }
                });
    }


    // ==========================================
    // VENDOR LOGIN
    // ==========================================

    @Override
    @Transactional(noRollbackFor = IllegalArgumentException.class)
    public VendorLoginResponse loginVendor(VendorLoginRequest request) {

        String loginId = request.getLoginId().trim();

        Optional<VendorAuth> vendorOptional;

        if (loginId.contains("@")) {
            vendorOptional = vendorAuthDao.findByEmail(
                    loginId.toLowerCase(java.util.Locale.ROOT));
        } else {
            vendorOptional = vendorAuthDao.findByUsername(loginId);
        }

        VendorAuth vendor = vendorOptional
                .orElseThrow(() -> new IllegalArgumentException(
                        "Invalid email/username or password"));

        LocalDateTime now = LocalDateTime.now();

        // 1. Check account lock
        if (vendor.getAccountLockedUntil() != null &&
                vendor.getAccountLockedUntil().isAfter(now)) {

            throw new IllegalArgumentException(
                    "Your account is temporarily locked. Please try again later.");
        }

        // 2. Google accounts cannot use password login
        if (vendor.getAuthProvider() != AuthProvider.LOCAL) {

            throw new IllegalArgumentException(
                    "Please login using Google authentication");
        }

        // 3. Check password
        if (vendor.getPassword() == null ||
                !passwordEncoder.matches(
                        request.getPassword(), vendor.getPassword())) {

            int failedAttempts = vendor.getFailedLoginAttempts() != null
                    ? vendor.getFailedLoginAttempts()
                    : 0;

            // Reset the previous count if an earlier lock has expired
            if (vendor.getAccountLockedUntil() != null &&
                    !vendor.getAccountLockedUntil().isAfter(now)) {
                failedAttempts = 0;
            }

            failedAttempts++;

            // Save failed attempts
            vendorAuthDao.updateFailedLoginAttempts(
                    vendor.getVendorId(),
                    failedAttempts
            );

            // Lock account after 5 failed attempts
            if (failedAttempts >= 5) {

                LocalDateTime lockedUntil = now.plusMinutes(15);

                vendorAuthDao.updateAccountLock(
                        vendor.getVendorId(),
                        lockedUntil
                );

                throw new IllegalArgumentException(
                        "Your account is locked for 15 minutes due to multiple failed login attempts.");
            }

            throw new IllegalArgumentException(
                    "Invalid email/username or password");
        }

        // 4. Check email verification
        if (!vendor.isEmailVerified()) {

            throw new IllegalArgumentException(
                    "Please verify your email before login");
        }

        // 5. Check account status
        if (vendor.getAccountStatus() != VendorAccountStatus.ACTIVE) {

            throw new IllegalArgumentException(
                    "Your vendor account is not active");
        }

        Optional<VendorAuthOtp> existingLoginOtp =
                vendorAuthOtpDao.findLatestOtp(
                        vendor.getVendorId(), VerificationType.LOGIN);

        VendorLoginResponse response = new VendorLoginResponse();
        response.setVendorId(vendor.getVendorId());
        response.setUsername(vendor.getUsername());
        response.setEmail(vendor.getEmail());
        response.setRequiresOtp(true);

        if (existingLoginOtp.isPresent()) {
            VendorAuthOtp pendingOtp = existingLoginOtp.get();
            LocalDateTime resendAvailableAt =
                    pendingOtp.getLastSentAt().plusSeconds(60);

            if (pendingOtp.getExpiresAt().isAfter(now)
                    && resendAvailableAt.isAfter(now)) {
                response.setVerificationId(pendingOtp.getVerificationId());
                response.setResendAvailableAt(resendAvailableAt);
                response.setMessage(
                        "A sign-in code was recently requested. Check your email or wait before resending.");
                return response;
            }

            vendorAuthOtpDao.markOtpAsConsumed(pendingOtp.getOtpId());
        }

        String verificationId = generateVerificationId();
        String otp = generateOtp();

        VendorAuthOtp loginOtp = new VendorAuthOtp();
        VendorAuth otpVendor = new VendorAuth();
        otpVendor.setVendorId(vendor.getVendorId());
        loginOtp.setVendorAuth(otpVendor);
        loginOtp.setVerificationId(verificationId);
        loginOtp.setOtpHash(hashOtp(otp));
        loginOtp.setVerificationType(VerificationType.LOGIN);
        loginOtp.setDestination(vendor.getEmail());
        loginOtp.setExpiresAt(now.plusMinutes(5));
        loginOtp.setAttempts(0);
        loginOtp.setMaxAttempts(5);
        loginOtp.setIsConsumed(false);
        loginOtp.setLastSentAt(now);

        if (vendorAuthOtpDao.saveOtp(loginOtp) != 1) {
            throw new IllegalStateException(
                    "Unable to create login verification code");
        }

        response.setVerificationId(verificationId);
        response.setResendAvailableAt(now.plusSeconds(60));
        response.setMessage(
                "A sign-in verification code has been sent to your email.");

        sendOtpAfterCommit(
                vendor.getEmail(),
                vendor.getUsername(),
                otp,
                VerificationType.LOGIN,
                emailSent -> {
                    response.setEmailSent(emailSent);
                    if (!emailSent) {
                        response.setMessage(
                                "Your password was accepted, but the sign-in code email could not be sent. Please use Resend code.");
                    }
                });

        return response;
    }
    

    // ==========================================
    // GOOGLE LOGIN
    // ==========================================

    @Override
    @Transactional
    public VendorLoginResponse loginWithGoogle(
            VendorGoogleLoginRequest request) {

        // 1. Verify Google ID token
        JsonNode googleUser = verifyGoogleIdToken(
                request.getIdToken());

        String googleId = googleUser.get("sub").asText();

        String email = googleUser.get("email")
                .asText()
                .trim()
                .toLowerCase(java.util.Locale.ROOT);

        String googleName = googleUser.path("name").asText("");

        boolean emailVerified =
                googleUser.path("email_verified").asBoolean(false);

        if (!emailVerified) {
            throw new IllegalArgumentException(
                    "Google email is not verified");
        }

        // 2. Find existing Google account using Google ID
        Optional<VendorAuth> googleVendor =
                vendorAuthDao.findByGoogleId(googleId);

        if (googleVendor.isPresent()) {

            VendorAuth vendor = googleVendor.get();

            if (!vendor.getEmail().equalsIgnoreCase(email)) {
                throw new IllegalArgumentException(
                        "Google account email does not match registered account");
            }

            if (vendor.getAccountStatus() != VendorAccountStatus.ACTIVE) {
                throw new IllegalArgumentException(
                        "Your vendor account is not active");
            }

            vendorAuthDao.updateLastLogin(vendor.getVendorId());

            return generateLoginResponse(
                    vendor, "Google login successful");
        }

        // 3. Check whether email already belongs to another account
        Optional<VendorAuth> existingVendor =
                vendorAuthDao.findByEmail(email);

        if (existingVendor.isPresent()) {

            if (existingVendor.get().getAuthProvider() == AuthProvider.LOCAL) {
                throw new IllegalArgumentException(
                        "This email is already registered using password login. Please use your existing login method.");
            }

            throw new IllegalArgumentException(
                    "This email is already associated with another Google account.");
        }

        // 4. Generate unique username
        String usernameBase = !googleName.isBlank()
                ? googleName
                : email.substring(0, email.indexOf("@"));

        usernameBase = usernameBase
                .replaceAll("[^A-Za-z0-9]", "")
                .toLowerCase(java.util.Locale.ROOT);

        if (usernameBase.isBlank()) {
            usernameBase = "vendor";
        }

        if (usernameBase.length() > 40) {
            usernameBase = usernameBase.substring(0, 40);
        }

        String username = usernameBase;
        int suffix = 1;

        while (vendorAuthDao.existsByUsername(username)) {
            username = usernameBase + suffix;
            suffix++;
        }

        // 5. Create Google vendor
        VendorAuth vendor = new VendorAuth();

        vendor.setUsername(username);
        vendor.setEmail(email);

        vendor.setPassword(null);
        vendor.setAuthProvider(AuthProvider.GOOGLE);
        vendor.setGoogleId(googleId);

        vendor.setRole(VendorRole.VENDOR);
        vendor.setAccountStatus(VendorAccountStatus.ACTIVE);

        vendor.setEmailVerified(true);
        vendor.setMobileVerified(false);
        vendor.setFailedLoginAttempts(0);

        // 6. Save vendor
        Long databaseId = vendorAuthDao.saveVendor(vendor);

        if (databaseId == null) {
            throw new IllegalStateException(
                    "Unable to register Google vendor");
        }

        // 7. Generate vendor ID
        String vendorId = String.format("CSVEN%03d", databaseId);

        int updated = vendorAuthDao.updateVendorId(
                databaseId, vendorId);

        if (updated != 1) {
            throw new IllegalStateException(
                    "Unable to generate vendor ID");
        }

        vendor.setVendorId(vendorId);

        // 8. Update last login
        vendorAuthDao.updateLastLogin(vendorId);

        // 9. Generate JWT response
        return generateLoginResponse(
                vendor, "Google registration and login successful");
    }


    // ==========================================
    // VERIFY GOOGLE ID TOKEN
    // ==========================================

    private JsonNode verifyGoogleIdToken(String idTokenString) {

        try {

            GoogleIdToken idToken =
                    googleIdTokenVerifier.verify(idTokenString);

            if (idToken == null) {
                throw new IllegalArgumentException(
                        "Invalid or expired Google ID token");
            }

            GoogleIdToken.Payload payload = idToken.getPayload();

            if (!Boolean.TRUE.equals(payload.getEmailVerified())) {
                throw new IllegalArgumentException(
                        "Google email is not verified");
            }

            if (payload.getSubject() == null ||
                    payload.getEmail() == null) {

                throw new IllegalArgumentException(
                        "Google account information is incomplete");
            }

            return objectMapper.valueToTree(payload);

        } catch (IllegalArgumentException e) {

            throw e;

        } catch (Exception e) {

            logger.error("Google token verification failed.", e);

            throw new IllegalArgumentException(
                    "Unable to verify Google account");
        }
    }


    // ==========================================
    // GENERATE LOGIN RESPONSE
    // ==========================================

    private VendorLoginResponse generateLoginResponse(
            VendorAuth vendor, String message) {

        String accessToken = jwtTokenProvider.generateAccessToken(
                vendor.getVendorId(),
                vendor.getUsername(),
                vendor.getRole().name());

        VendorLoginResponse response = new VendorLoginResponse();
        
        // Vendor Details
        response.setVendorId(vendor.getVendorId());
        response.setUsername(vendor.getUsername());
        response.setEmail(vendor.getEmail());

        response.setAccessToken(accessToken);

        // Refresh token generation is not wired into this service yet.
        response.setRefreshToken(null);

        response.setTokenType("Bearer");

        response.setExpiresIn(
                jwtTokenProvider.getAccessTokenExpirationInSeconds());

        response.setAccountStatus(
                vendor.getAccountStatus().name());

        response.setMessage(message);

        return response;
    }


    // ==========================================
    // GET VENDOR PROFILE
    // ==========================================

    @Override
    public VendorProfileResponse getVendorProfile(String vendorId) {

        VendorAuth vendor = vendorAuthDao.findByVendorId(vendorId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Vendor profile not found"));

        VendorProfileResponse response =
                new VendorProfileResponse();

        response.setUsername(vendor.getUsername());
        response.setEmail(vendor.getEmail());
        response.setCountryCode(vendor.getCountryCode());
        response.setMobileNumber(vendor.getMobileNumber());

        response.setRole(
                vendor.getRole() != null
                        ? vendor.getRole().name()
                        : null);

        response.setAccountStatus(
                vendor.getAccountStatus() != null
                        ? vendor.getAccountStatus().name()
                        : null);

        response.setEmailVerified(vendor.isEmailVerified());
        response.setMobileVerified(vendor.isMobileVerified());

        response.setAuthProvider(
                vendor.getAuthProvider() != null
                        ? vendor.getAuthProvider().name()
                        : null);

        response.setVendorAddress(vendor.getVendorAddress());
        response.setVendorLocation(vendor.getVendorLocation());

        response.setLatitude(vendor.getLatitude());
        response.setLongitude(vendor.getLongitude());

        response.setVendorIdProofType(
                vendor.getVendorIdProofType() != null
                        ? vendor.getVendorIdProofType().name()
                        : null);

        response.setVendorIdProofNumber(
                vendor.getVendorIdProofNumber());

        response.setVendorIdProofDocument(
                vendor.getVendorIdProofDocument());

        response.setCreatedAt(vendor.getCreatedAt());
        response.setLastLogin(vendor.getLastLogin());

        return response;
    }
    
 // ==========================================
 // FORGOT PASSWORD
 // ==========================================

 @Override
 @Transactional
 public VendorPasswordResetResponse forgotPassword(String email) {

     VendorPasswordResetResponse response =
             new VendorPasswordResetResponse();

     if (email == null || email.isBlank()) {
         throw new IllegalArgumentException("Email address is required");
     }

     String normalizedEmail = email.trim().toLowerCase(
             java.util.Locale.ROOT
     );

     Optional<VendorAuth> vendorOptional =
             vendorAuthDao.findByEmail(normalizedEmail);

     if (vendorOptional.isEmpty()) {
         throw new IllegalArgumentException(
                 "No vendor account found with email: " + normalizedEmail + ". Please check your email or register."
         );
     }

     VendorAuth vendor = vendorOptional.get();

     // Google accounts cannot reset passwords through this flow
     if (vendor.getAuthProvider() != AuthProvider.LOCAL) {
         throw new IllegalArgumentException(
                 "This account was registered with Google sign-in. Please log in using Google."
         );
     }

     // Generate secure 6-digit reset OTP
     String resetOtp = generateOtp();

     // Log OTP to server console for testing/debugging
     System.out.println("==================================================");
     System.out.println(">>> VENDOR PASSWORD RESET OTP FOR " + normalizedEmail + ": " + resetOtp + " <<<");
     System.out.println("==================================================");

     // Store only the SHA-256 hash
     String tokenHash = hashPasswordResetToken(resetOtp);

     LocalDateTime expiryTime =
             LocalDateTime.now().plusMinutes(15);

     // Invalidate previously generated reset tokens
     vendorAuthPasswordResetDao.invalidateAllByVendorId(
             vendor.getVendorId()
     );

     // Create password reset entity
     VendorAuthPasswordReset reset =
             new VendorAuthPasswordReset();

     VendorAuth vendorReference = new VendorAuth();
     vendorReference.setVendorId(vendor.getVendorId());

     reset.setVendorAuth(vendorReference);
     reset.setTokenHash(tokenHash);
     reset.setExpiresAt(expiryTime);
     reset.setIsUsed(false);

     int saved =
             vendorAuthPasswordResetDao.savePasswordResetToken(reset);

     if (saved != 1) {
         throw new IllegalStateException(
                 "Unable to generate password reset token"
         );
     }

     // Send OTP email only after successful transaction commit
     sendPasswordResetEmailAfterCommit(
             normalizedEmail,
             resetOtp,
             vendor.getUsername()
     );

     logger.info("Password reset OTP generated and email dispatched for vendor {}", vendor.getVendorId());

     response.setMessage(
             "A 6-digit password reset OTP has been sent to " + normalizedEmail
     );

     return response;
 }


 // ==========================================
 // RESET PASSWORD
 // ==========================================

 @Override
 @Transactional
 public VendorPasswordResetResponse resetPassword(
         VendorResetPasswordRequest request) {

     VendorPasswordResetResponse response =
             new VendorPasswordResetResponse();

     // Validate password confirmation
     if (!request.getNewPassword().equals(
             request.getConfirmPassword())) {

         throw new IllegalArgumentException(
                 "New password and confirm password do not match"
         );
     }

     String rawToken = request.getResetToken();
     if (rawToken == null || rawToken.isBlank()) {
         rawToken = request.getOtp();
     }
     if (rawToken == null || rawToken.isBlank()) {
         throw new IllegalArgumentException(
                 "6-digit reset OTP is required"
         );
     }

     // Hash the received reset OTP / token
     String tokenHash = hashPasswordResetToken(
             rawToken.trim()
     );

     // Find valid, unused and non-expired token
     VendorAuthPasswordReset reset =
             vendorAuthPasswordResetDao.findValidToken(tokenHash)
                     .orElseThrow(() -> new IllegalArgumentException(
                             "Invalid, expired or already used OTP"
                     ));

     String vendorId = reset.getVendorAuth().getVendorId();

     // Verify that the vendor account exists
     VendorAuth vendor = vendorAuthDao.findByVendorId(vendorId)
             .orElseThrow(() -> new IllegalArgumentException(
                     "Vendor account not found"
             ));

     // If email was provided in request, verify it matches
     if (request.getEmail() != null && !request.getEmail().isBlank()) {
         String normalizedEmail = request.getEmail().trim().toLowerCase(java.util.Locale.ROOT);
         if (!normalizedEmail.equalsIgnoreCase(vendor.getEmail())) {
             throw new IllegalArgumentException(
                     "OTP does not match the provided email address"
             );
         }
     }

     // Only local accounts can reset passwords through this flow
     if (vendor.getAuthProvider() != AuthProvider.LOCAL) {
         throw new IllegalArgumentException(
                 "Password reset is not available for Google accounts"
         );
     }

     // Atomically mark token as used
     int tokenUpdated =
             vendorAuthPasswordResetDao.markAsUsed(reset.getResetId());

     if (tokenUpdated != 1) {
         throw new IllegalArgumentException(
                 "Reset OTP is invalid, expired or already used"
         );
     }

     // Encode the new password
     String encodedPassword = passwordEncoder.encode(
             request.getNewPassword()
     );

     // Update vendor password
     int passwordUpdated = vendorAuthDao.updatePassword(
             vendorId,
             encodedPassword
     );

     if (passwordUpdated != 1) {
         throw new IllegalStateException(
                 "Unable to update vendor password"
         );
     }

     // Invalidate any other outstanding reset tokens
     vendorAuthPasswordResetDao.invalidateAllByVendorId(vendorId);

     response.setMessage(
             "Your password has been reset successfully. Please log in with your new password."
     );

     return response;
 }


 // ==========================================
 // HASH PASSWORD RESET TOKEN USING SHA-256
 // ==========================================

 private String hashPasswordResetToken(String token) {

     try {
         MessageDigest digest =
                 MessageDigest.getInstance("SHA-256");

         byte[] hash = digest.digest(
                 token.getBytes(StandardCharsets.UTF_8)
         );

         return Base64.getUrlEncoder()
                 .withoutPadding()
                 .encodeToString(hash);

     } catch (Exception e) {
         throw new IllegalStateException(
                 "Unable to securely process password reset token",
                 e
         );
     }
 }


 // ==========================================
 // SEND PASSWORD RESET EMAIL AFTER COMMIT
 // ==========================================

 private void sendPasswordResetEmailAfterCommit(
         String email,
         String resetOtp,
         String username) {

     if (!TransactionSynchronizationManager.isSynchronizationActive()) {
         throw new IllegalStateException(
                 "Transaction synchronization is unavailable"
         );
     }

     TransactionSynchronizationManager.registerSynchronization(
             new TransactionSynchronization() {

                 @Override
                 public void afterCommit() {

                     try {
                         emailService.sendPasswordResetEmail(
                                 email,
                                 resetOtp,
                                 username
                         );

                         logger.info(
                                 "Vendor password reset email sent successfully to " + email
                         );

                     } catch (Exception e) {
                         System.err.println(">>> ERROR SENDING PASSWORD RESET EMAIL TO " + email + ": " + e.getMessage());
                         logger.error(
                                 "Unable to send vendor password reset email to " + email,
                                 e
                         );
                     }
                 }
             }
     );
 }
}
