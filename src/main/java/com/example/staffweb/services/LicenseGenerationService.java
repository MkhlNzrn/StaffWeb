package com.example.staffweb.services;

import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Service;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

import java.nio.charset.StandardCharsets;

import static lombok.AccessLevel.PRIVATE;

@Log4j2
@Service
@RequiredArgsConstructor
@FieldDefaults(makeFinal = true, level = PRIVATE)
public class LicenseGenerationService {

    public String makeKey(String deviceId) throws Exception {
        String data = "SM|" + normalize(deviceId);

        Mac mac = Mac.getInstance("HmacSHA256");
        mac.init(new SecretKeySpec(SECRET, "HmacSHA256"));
        byte[] out = mac.doFinal(data.getBytes(StandardCharsets.UTF_8));

        String hex = toHex(out).substring(0, 16);
        return hex.substring(0,4) + "-" + hex.substring(4,8) + "-" + hex.substring(8,12) + "-" + hex.substring(12,16);
    }

    private byte[] SECRET = new byte[] {
            (byte)0x4E,(byte)0x41,(byte)0x5A,(byte)0x41,(byte)0x52,(byte)0x49,(byte)0x53,(byte)0x5F,
            (byte)0x32,(byte)0x30,(byte)0x32,(byte)0x36,(byte)0x5F,(byte)0x4B,(byte)0x45,(byte)0x59,
            (byte)0x5F,(byte)0x48,(byte)0x4D,(byte)0x41,(byte)0x43,(byte)0x5F,(byte)0x53,(byte)0x48,
            (byte)0x41,(byte)0x32,(byte)0x35,(byte)0x36,(byte)0x5F,(byte)0x21,(byte)0x21,(byte)0x21
    };

    private String normalize(String s) {
        return s.trim().replace("-", "").toUpperCase();
    }

    private String toHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder();
        for (byte b : bytes) sb.append(String.format("%02X", b));
        return sb.toString();
    }

}
