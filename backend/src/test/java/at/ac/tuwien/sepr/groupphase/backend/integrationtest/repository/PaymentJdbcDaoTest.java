package at.ac.tuwien.sepr.groupphase.backend.integrationtest.repository;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.PaymentCreateDto;
import at.ac.tuwien.sepr.groupphase.backend.repository.PaymentJdbcDao;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.transaction.annotation.Transactional;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

@ActiveProfiles({"test", "datagen"})
@SpringBootTest
@Transactional
@Sql(scripts = "/sql/insertData.sql", executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
public class PaymentJdbcDaoTest {

    @Autowired
    private PaymentJdbcDao paymentJdbcDao;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private PaymentCreateDto samplePaymentDto;

    @BeforeEach
    void setUp() {
        samplePaymentDto = new PaymentCreateDto(
            -8, // buyerId
            -1, // articleId
            9.99, // amount
            "card", // method
            "COMPLETED", // status
            LocalDateTime.of(2024, 5, 20, 10, 30, 0) // paidAt
        );
    }

    @Test
    void create_whenGivenValidDto_shouldReturnGeneratedIdAndInsertRow() {
        int generatedId = paymentJdbcDao.create(samplePaymentDto);

        assertThat(generatedId).isPositive();

        Map<String, Object> insertedPayment = jdbcTemplate.queryForMap("SELECT * FROM payment WHERE id = ?", generatedId);

        assertThat(insertedPayment).isNotNull();
        assertThat(insertedPayment.get("id")).isEqualTo(generatedId);
        assertThat(insertedPayment.get("buyer_id")).isEqualTo(samplePaymentDto.buyerId());
        assertThat(insertedPayment.get("article_id")).isEqualTo(samplePaymentDto.articleId());
        assertThat((Double) insertedPayment.get("amount")).isEqualTo(samplePaymentDto.amount());
        assertThat(insertedPayment.get("method")).isEqualTo(samplePaymentDto.method());
        assertThat(insertedPayment.get("status")).isEqualTo(samplePaymentDto.status());
        Timestamp paidAtTimestamp = (Timestamp) insertedPayment.get("paid_at");
        assertThat(paidAtTimestamp.toLocalDateTime()).isEqualTo(samplePaymentDto.paidAt());
    }

    @Test
    void create_whenPaidAtIsNull_shouldInsertRowSuccessfully() {
        PaymentCreateDto paymentWithoutDate = new PaymentCreateDto(
            -8, // buyerId
            -2, // articleId
            14.50, // amount
            "cash", // method
            "PENDING", // status
            null // paidAt
        );

        int generatedId = paymentJdbcDao.create(paymentWithoutDate);

        assertThat(generatedId).isPositive();

        Map<String, Object> insertedPayment = jdbcTemplate.queryForMap("SELECT * FROM payment WHERE id = ?", generatedId);

        assertThat(insertedPayment).isNotNull();
        assertThat(insertedPayment.get("id")).isEqualTo(generatedId);
        assertThat(insertedPayment.get("buyer_id")).isEqualTo(paymentWithoutDate.buyerId());
        assertThat(insertedPayment.get("article_id")).isEqualTo(paymentWithoutDate.articleId());
        assertThat(insertedPayment.get("status")).isEqualTo(paymentWithoutDate.status());
        assertThat(insertedPayment.get("paid_at")).isNull();
    }
}
