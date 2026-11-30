package com.autokart.repository;

import com.autokart.entity.Enquiry;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EnquiryRepository extends JpaRepository<Enquiry, Long> {
    List<Enquiry> findAllByOrderByDateDesc();
}
