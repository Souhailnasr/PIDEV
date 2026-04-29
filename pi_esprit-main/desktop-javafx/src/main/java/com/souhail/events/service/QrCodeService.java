package com.souhail.events.service;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.WriterException;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;

public class QrCodeService {

    // Valeurs par defaut si db.properties ne definit pas les cles billet.*
    // IMPORTANT : doivent etre IDENTIQUES a celles de Symfony (.env.local) :
    //   BILLET_SECRET / BILLET_BASE_URL
    private static final String DEFAULT_SECRET   = "souhail_billet_shared_secret_2026";
    private static final String DEFAULT_BASE_URL = "http://127.0.0.1:8000";

    private final String secret;
    private final String baseUrl;

    public QrCodeService() {
        Properties p = new Properties();
        try (InputStream in = QrCodeService.class.getResourceAsStream("/db.properties")) {
            if (in != null) p.load(in);
        } catch (IOException ignored) {}
        this.secret  = p.getProperty("billet.secret",   DEFAULT_SECRET);
        this.baseUrl = p.getProperty("billet.base.url", DEFAULT_BASE_URL);
    }

    /** Token deterministe HMAC-SHA256 (16 hex chars). Meme calcul que Symfony\QrCodeService::token. */
    public String token(int reservationId) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            byte[] h = mac.doFinal(String.valueOf(reservationId).getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder(64);
            for (byte b : h) hex.append(String.format("%02x", b));
            return hex.substring(0, 16);
        } catch (Exception e) {
            throw new RuntimeException("HMAC indisponible : " + e.getMessage(), e);
        }
    }

    /** URL publique de validation du billet, identique cote Symfony. */
    public String buildPayload(int reservationId) {
        String base = baseUrl.endsWith("/") ? baseUrl.substring(0, baseUrl.length() - 1) : baseUrl;
        return base + "/billet/" + reservationId + "/" + token(reservationId);
    }

    public byte[] generatePng(String payload, int size) throws WriterException, IOException {
        Map<EncodeHintType, Object> hints = new HashMap<>();
        hints.put(EncodeHintType.ERROR_CORRECTION, ErrorCorrectionLevel.M);
        hints.put(EncodeHintType.MARGIN, 1);
        hints.put(EncodeHintType.CHARACTER_SET, "UTF-8");

        BitMatrix matrix = new QRCodeWriter().encode(payload, BarcodeFormat.QR_CODE, size, size, hints);
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        MatrixToImageWriter.writeToStream(matrix, "PNG", baos);
        return baos.toByteArray();
    }
}
