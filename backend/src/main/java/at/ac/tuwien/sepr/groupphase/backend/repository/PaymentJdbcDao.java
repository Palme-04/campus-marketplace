package at.ac.tuwien.sepr.groupphase.backend.repository;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.PaymentCreateDto;

import java.time.LocalDateTime;

public interface PaymentJdbcDao {

    public int create(PaymentCreateDto dto);
}
