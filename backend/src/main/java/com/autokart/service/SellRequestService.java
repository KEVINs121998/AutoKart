package com.autokart.service;

import com.autokart.dto.SellRequestCreate;
import com.autokart.dto.SellRequestResponse;
import com.autokart.entity.SellRequest;
import com.autokart.entity.User;
import com.autokart.enums.Role;
import com.autokart.enums.SellRequestStatus;
import com.autokart.exception.BadRequestException;
import com.autokart.exception.NotFoundException;
import com.autokart.repository.SellRequestRepository;
import com.autokart.repository.UserRepository;
import java.time.Year;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SellRequestService {

    private final SellRequestRepository sellRequestRepository;
    private final UserRepository userRepository;

    public SellRequestService(
            SellRequestRepository sellRequestRepository,
            UserRepository userRepository) {
        this.sellRequestRepository = sellRequestRepository;
        this.userRepository = userRepository;
    }

    public SellRequestResponse submit(String email, SellRequestCreate request) {
        if (request.year() > Year.now().getValue()) {
            throw new BadRequestException("Manufacturing year cannot be in the future.");
        }
        User seller = findUser(email);
        if (seller.getRole() != Role.USER) {
            throw new BadRequestException("Only customer accounts can submit a car for sale.");
        }
        SellRequest sellRequest = new SellRequest(
                seller,
                request.carName().trim(),
                request.year(),
                request.km(),
                request.owners(),
                request.condition(),
                request.transmission(),
                request.fuelType(),
                request.expectedPrice(),
                request.location().trim(),
                request.description().trim(),
                request.image()
        );
        return SellRequestResponse.from(sellRequestRepository.save(sellRequest));
    }

    public List<SellRequestResponse> getMyRequests(String email) {
        List<SellRequestResponse> result = new ArrayList<>();
        for (SellRequest request :
                sellRequestRepository.findBySellerEmailIgnoreCaseOrderBySubmittedOnDesc(email)) {
            result.add(SellRequestResponse.from(request));
        }
        return result;
    }

    public List<SellRequestResponse> getAllRequests() {
        List<SellRequestResponse> result = new ArrayList<>();
        for (SellRequest request : sellRequestRepository.findAllByOrderBySubmittedOnDesc()) {
            result.add(SellRequestResponse.from(request));
        }
        return result;
    }

    @Transactional
    public SellRequestResponse updateStatus(Long id, String status) {
        SellRequest request = sellRequestRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Sell request not found."));
        try {
            request.setStatus(SellRequestStatus.valueOf(status.trim().toUpperCase(Locale.ROOT)));
        } catch (IllegalArgumentException exception) {
            throw new BadRequestException("Status must be Pending, Approved, or Rejected.");
        }
        return SellRequestResponse.from(request);
    }

    public void deleteRequest(Long id) {
        sellRequestRepository.delete(sellRequestRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Sell request not found.")));
    }

    private User findUser(String email) {
        return userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new NotFoundException("Account not found."));
    }
}
