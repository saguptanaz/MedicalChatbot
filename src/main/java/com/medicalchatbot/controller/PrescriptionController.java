
package com.medicalchatbot.controller;

import com.medicalchatbot.service.PrescriptionOCRService;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

@Controller
public class PrescriptionController {

    private final PrescriptionOCRService prescriptionOCRService;

    public PrescriptionController(PrescriptionOCRService prescriptionOCRService) {
        this.prescriptionOCRService = prescriptionOCRService;
    }

    // Open Prescription Scanner Page
    @GetMapping("/prescription")
    public String prescriptionPage() {
        return "prescription";
    }

    // Scan Prescription API
    @ResponseBody
    @PostMapping(
            value = "/api/prescription/scan",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    public Map<String, String> scanPrescription(
            @RequestParam("image") MultipartFile image) {

        String extractedText =
                prescriptionOCRService.extractText(image);

        return Map.of("extractedText", extractedText);
    }
}
