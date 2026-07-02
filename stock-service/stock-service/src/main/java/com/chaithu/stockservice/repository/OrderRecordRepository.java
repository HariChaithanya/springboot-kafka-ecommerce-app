package com.chaithu.stockservice.repository;

import com.chaithu.stockservice.entity.OrderRecord;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderRecordRepository extends JpaRepository<OrderRecord, String> {
}
