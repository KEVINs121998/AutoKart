package com.autokart.service;

import com.autokart.dto.UpdateProfileRequest;
import com.autokart.dto.UserResponse;
import com.autokart.entity.User;
import com.autokart.enums.Role;
import com.autokart.exception.ConflictException;
import com.autokart.exception.NotFoundException;
import com.autokart.repository.BookingRepository;
import com.autokart.repository.InventoryRepository;
import com.autokart.repository.SellRequestRepository;
import com.autokart.repository.UserRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final BookingRepository bookingRepository;
    private final SellRequestRepository sellRequestRepository;
    private final InventoryRepository inventoryRepository;

    public UserService(
            UserRepository userRepository,
            BookingRepository bookingRepository,
            SellRequestRepository sellRequestRepository,
            InventoryRepository inventoryRepository) {
        this.userRepository = userRepository;
        this.bookingRepository = bookingRepository;
        this.sellRequestRepository = sellRequestRepository;
        this.inventoryRepository = inventoryRepository;
    }

    public UserResponse updateProfile(String email, UpdateProfileRequest request) {
        User user = findUser(email);
        user.setName(request.name().trim());
        user.setPno(request.pno());
        user.setCity(request.city().trim());
        user.setAddress(request.address().trim());
        return UserResponse.from(userRepository.save(user));
    }

    public List<UserResponse> getAllUsers() {
        List<UserResponse> users = new java.util.ArrayList<>();
        for (User user : userRepository.findAll()) {
            users.add(UserResponse.from(user));
        }
        return users;
    }

    @Transactional
    public void deleteUser(Long id, String adminEmail) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("User not found."));
        if (user.getRole() == Role.ADMIN) {
            throw new ConflictException("Admin accounts cannot be deleted here.");
        }
        if (user.getEmail().equalsIgnoreCase(adminEmail)) {
            throw new ConflictException("You cannot delete your own account.");
        }
        if (bookingRepository.existsByUserId(id) || sellRequestRepository.existsBySellerId(id)) {
            throw new ConflictException(
                    "This user has bookings or sell requests and cannot be deleted.");
        }
        inventoryRepository.deleteByUserEmailIgnoreCase(user.getEmail());
        userRepository.delete(user);
    }

    private User findUser(String email) {
        return userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new NotFoundException("Account not found."));
    }
}
