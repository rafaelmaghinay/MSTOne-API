package com.mstiniofoodplant.mstone.service.ocr;

import java.util.List;

public interface ReceivingOcrProvider {
    String providerName();
    String extractStructuredJson(List<ReceivingOcrImage> images, String prompt);
}
