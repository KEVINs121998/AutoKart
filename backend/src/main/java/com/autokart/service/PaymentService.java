package com.autokart.service;

import com.autokart.dto.BookingResponse;
import com.autokart.dto.PaymentOrderResponse;
import com.autokart.dto.PaymentVerificationRequest;
import com.autokart.entity.Booking;
import com.autokart.entity.Car;
import com.autokart.entity.InventoryItem;
import com.autokart.entity.PaymentOrder;
import com.autokart.entity.PaymentOrderItem;
import com.autokart.entity.User;
import com.autokart.enums.PaymentStatus;
import com.autokart.exception.BadRequestException;
import com.autokart.exception.ConflictException;
import com.autokart.exception.NotFoundException;
import com.autokart.repository.BookingRepository;
import com.autokart.repository.InventoryRepository;
import com.autokart.repository.PaymentOrderRepository;
import com.autokart.repository.UserRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PaymentService {

    private final RazorpayGateway razorpayGateway;
    private final PaymentOrderRepository paymentOrderRepository;
    private final BookingRepository bookingRepository;
    private final InventoryRepository inventoryRepository;
    private final UserRepository userRepository;
    private final CarPricePolicy carPricePolicy;

    public PaymentService(
            RazorpayGateway razorpayGateway,
            PaymentOrderRepository paymentOrderRepository,
            BookingRepository bookingRepository,
            InventoryRepository inventoryRepository,
            UserRepository userRepository,
            CarPricePolicy carPricePolicy) {
        this.razorpayGateway = razorpayGateway;
        this.paymentOrderRepository = paymentOrderRepository;
        this.bookingRepository = bookingRepository;
        this.inventoryRepository = inventoryRepository;
        this.userRepository = userRepository;
        this.carPricePolicy = carPricePolicy;
    }

    @Transactional
    public PaymentOrderResponse createOrder(String email) {
        User user = findUser(email);
        List<InventoryItem> inventoryItems = inventoryRepository.findByUserEmailIgnoreCase(email);
        if (inventoryItems.isEmpty()) {
            throw new BadRequestException("Add at least one available car before checkout.");
        }

        long amountPaise = 0;
        for (InventoryItem item : inventoryItems) {
            Car car = item.getCar();
            if (!car.isAvailable() || bookingRepository.existsByCarId(car.getId())) {
                throw new ConflictException("A selected car is no longer available.");
            }
            amountPaise = Math.addExact(
                    amountPaise, toPaise(carPricePolicy.priceFor(car)));
        }

        String orderId = razorpayGateway.createOrder(amountPaise, UUID.randomUUID().toString());
        PaymentOrder paymentOrder = new PaymentOrder(orderId, user, amountPaise);
        for (InventoryItem item : inventoryItems) {
            paymentOrder.addItem(new PaymentOrderItem(
                    item.getCar(), carPricePolicy.priceFor(item.getCar())));
        }
        paymentOrderRepository.save(paymentOrder);
        return new PaymentOrderResponse(
                razorpayGateway.getTestKeyId(), orderId, amountPaise, "INR");
    }

    @Transactional
    public List<BookingResponse> verifyPayment(
            String email, PaymentVerificationRequest request) {
        PaymentOrder paymentOrder = paymentOrderRepository
                .findByRazorpayOrderId(request.orderId())
                .orElseThrow(() -> new NotFoundException("Payment order not found."));
        User user = findUser(email);
        if (!paymentOrder.getUser().getId().equals(user.getId())) {
            throw new NotFoundException("Payment order not found.");
        }
        if (paymentOrder.getStatus() != PaymentStatus.PENDING) {
            throw new ConflictException("This payment has already been processed.");
        }
        if (!razorpayGateway.verifySignature(
                request.orderId(), request.paymentId(), request.signature())) {
            throw new BadRequestException("The Razorpay payment signature is invalid.");
        }

        for (PaymentOrderItem item : paymentOrder.getItems()) {
            Car car = item.getCar();
            if (!car.isAvailable() || bookingRepository.existsByCarId(car.getId())) {
                throw new ConflictException("A paid car is no longer available.");
            }
        }

        LocalDate today = LocalDate.now();
        List<BookingResponse> bookings = new ArrayList<>();
        List<Long> carIds = new ArrayList<>();
        for (PaymentOrderItem item : paymentOrder.getItems()) {
            Car car = item.getCar();
            Booking booking = new Booking(user, car, today, today, item.getAmount());
            car.setAvailable(false);
            bookings.add(BookingResponse.from(bookingRepository.save(booking)));
            carIds.add(car.getId());
        }
        inventoryRepository.deleteByUserEmailIgnoreCaseAndCarIdIn(email, carIds);
        paymentOrder.setStatus(PaymentStatus.PAID);
        paymentOrderRepository.save(paymentOrder);
        return bookings;
    }

    private User findUser(String email) {
        return userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new NotFoundException("Account not found."));
    }

    private long toPaise(BigDecimal amountRupees) {
        return amountRupees.movePointRight(2).longValueExact();
    }
}
