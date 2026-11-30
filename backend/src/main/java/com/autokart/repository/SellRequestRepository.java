package com.autokart.repository;

import com.autokart.entity.SellRequest;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SellRequestRepository extends JpaRepository<SellRequest, Long> {
    List<SellRequest> findBySellerEmailIgnoreCaseOrderBySubmittedOnDesc(String email);

    List<SellRequest> findAllByOrderBySubmittedOnDesc();

    boolean existsBySellerId(Long sellerId);
}
