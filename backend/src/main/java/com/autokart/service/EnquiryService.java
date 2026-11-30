package com.autokart.service;

import com.autokart.dto.EnquiryCreateRequest;
import com.autokart.dto.EnquiryResponse;
import com.autokart.entity.Enquiry;
import com.autokart.enums.EnquiryStatus;
import com.autokart.exception.BadRequestException;
import com.autokart.exception.NotFoundException;
import com.autokart.repository.EnquiryRepository;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import org.springframework.stereotype.Service;

@Service
public class EnquiryService {

    private final EnquiryRepository enquiryRepository;

    public EnquiryService(EnquiryRepository enquiryRepository) {
        this.enquiryRepository = enquiryRepository;
    }

    public EnquiryResponse submit(EnquiryCreateRequest request) {
        String subject = request.subject() == null || request.subject().isBlank()
                ? "General enquiry" : request.subject().trim();
        Enquiry enquiry = new Enquiry(
                request.name().trim(),
                request.email().trim().toLowerCase(Locale.ROOT),
                request.phone(),
                subject,
                request.message().trim()
        );
        return EnquiryResponse.from(enquiryRepository.save(enquiry));
    }

    public List<EnquiryResponse> getAllEnquiries() {
        List<EnquiryResponse> result = new ArrayList<>();
        for (Enquiry enquiry : enquiryRepository.findAllByOrderByDateDesc()) {
            result.add(EnquiryResponse.from(enquiry));
        }
        return result;
    }

    public EnquiryResponse updateStatus(Long id, String status) {
        Enquiry enquiry = enquiryRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Enquiry not found."));
        try {
            enquiry.setStatus(EnquiryStatus.valueOf(status.trim().toUpperCase(Locale.ROOT)));
        } catch (IllegalArgumentException exception) {
            throw new BadRequestException("Status must be New, Read, or Replied.");
        }
        return EnquiryResponse.from(enquiryRepository.save(enquiry));
    }

    public void deleteEnquiry(Long id) {
        enquiryRepository.delete(enquiryRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Enquiry not found.")));
    }
}
