package at.ac.tuwien.sepr.groupphase.backend.repository.impl;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.PaymentCreateDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ReportCreateDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ReportListEntryDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ReportSingleUpdateDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ReportStatus;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ReportUpdateDto;
import at.ac.tuwien.sepr.groupphase.backend.repository.PaymentJdbcDao;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Repository
public class PaymentJdbcDaoImpl implements PaymentJdbcDao {
    private final JdbcTemplate jdbc;

    public PaymentJdbcDaoImpl(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }


    @Override
    public int create(PaymentCreateDto dto) {
        String sql = """
        INSERT INTO payment (buyer_id, article_id, amount, method, status, paid_at)
        VALUES (?, ?, ?, ?, ?, ?)
            """;



        KeyHolder keyHolder = new GeneratedKeyHolder();

        jdbc.update(con -> {
            PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setInt(1, dto.buyerId());
            ps.setInt(2, dto.articleId());
            ps.setDouble(3, dto.amount());
            ps.setString(4, dto.method());
            ps.setString(5, dto.status());
            ps.setObject(6, dto.paidAt());
            return ps;
        }, keyHolder);

        return Objects.requireNonNull(keyHolder.getKey()).intValue();
    }
}