package com.mstiniofoodplant.mstone.service.ocr;

public record ReceivingOcrImage(
        String formLabel,
        String mimeType,
        byte[] bytes
) {}
