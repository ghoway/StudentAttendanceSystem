package com.attendance.util;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.MultiFormatWriter;
import com.google.zxing.WriterException;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel;

import java.io.File;
import java.io.IOException;
import java.nio.file.FileSystems;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

public class QRCodeUtil {

    public static boolean generateQRCode(String data, String filePath) {
        try {
            String charset = "UTF-8";
            Map<EncodeHintType, ErrorCorrectionLevel> hashMap = new HashMap<>();
            hashMap.put(EncodeHintType.ERROR_CORRECTION, ErrorCorrectionLevel.L);

            // Create QR code
            BitMatrix matrix = new MultiFormatWriter().encode(
                new String(data.getBytes(charset), charset),
                BarcodeFormat.QR_CODE, 200, 200, hashMap);

            // Ensure directory exists
            File file = new File(filePath);
            file.getParentFile().mkdirs();

            // Write to file
            Path path = FileSystems.getDefault().getPath(filePath);
            MatrixToImageWriter.writeToPath(matrix, "PNG", path);

            System.out.println("QR Code generated successfully: " + filePath);
            return true;

        } catch (WriterException | IOException e) {
            System.err.println("Error generating QR code: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    public static String generateStudentQRPath(String studentId, String studentName) {
        // Create filename format: NIM_NAMA.png
        String cleanName = studentName.replaceAll("[^a-zA-Z0-9]", "_");
        String fileName = studentId + "_" + cleanName + ".png";
        return "qr_codes/" + fileName;
    }
}