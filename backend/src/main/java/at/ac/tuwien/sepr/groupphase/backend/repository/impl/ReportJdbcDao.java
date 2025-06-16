package at.ac.tuwien.sepr.groupphase.backend.repository.impl;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ReportCreateDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ReportDetailDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ReportListEntryDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ReportSingleUpdateDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ReportStatus;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ReportUpdateDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.ChatMessage;
import at.ac.tuwien.sepr.groupphase.backend.repository.ReportDao;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Repository
public class ReportJdbcDao implements ReportDao {

    private final JdbcTemplate jdbc;

    public ReportJdbcDao(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public List<ReportListEntryDto> getAllReports() {
        String sql = """
            SELECT reported_id,
                   COUNT(*) AS report_count,
                   CASE WHEN MIN(status) = 'PENDING' THEN 'PENDING'
                        ELSE 'RESOLVED' END AS status,
                   MAX(violation_1) AS has_violation_1,
                   MAX(violation_2) AS has_violation_2,
                   MAX(violation_3) AS has_violation_3,
                   MAX(violation_4) AS has_violation_4
            FROM report
            GROUP BY reported_id
            ORDER BY MAX(created_at) DESC
            """;
        return jdbc.query(sql, (rs, rn) -> {
            List<Integer> violations = new ArrayList<>();
            if (rs.getBoolean("has_violation_1")) {
                violations.add(1);
            }
            if (rs.getBoolean("has_violation_2")) {
                violations.add(2);
            }
            if (rs.getBoolean("has_violation_3")) {
                violations.add(3);
            }
            if (rs.getBoolean("has_violation_4")) {
                violations.add(4);
            }

            return new ReportListEntryDto(
                rs.getInt("reported_id"),
                rs.getLong("report_count"),
                ReportStatus.valueOf(rs.getString("status")),
                violations
            );
        });
    }

    @Override
    public void updateStatus(ReportUpdateDto reportUpdateDto) {
        String sql = """
            UPDATE report
               SET status = ?
             WHERE reported_id = ?
            """;
        jdbc.update(sql, reportUpdateDto.status().name(), reportUpdateDto.reportedId());
    }

    @Override
    public void updateStatusById(ReportSingleUpdateDto dto) {
        String sql = """
        UPDATE report
           SET status = ?
         WHERE id = ?
            """;
        jdbc.update(sql, dto.status().name(), dto.id());
    }

    @Override
    public int create(ReportCreateDto reportToCreate) {
        String sql = """
        INSERT INTO report (reported_id, reporter_id, report_message, status, created_at, violation_1, violation_2, violation_3, violation_4, chat_id)
        VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
            """;

        KeyHolder keyHolder = new GeneratedKeyHolder();

        jdbc.update(con -> {
            PreparedStatement ps = con.prepareStatement(sql, new String[]{"ID"});
            ps.setInt(1, reportToCreate.reportedId());
            ps.setInt(2, reportToCreate.reporterId());
            ps.setString(3, reportToCreate.reportMessage());
            ps.setObject(4, reportToCreate.status().name());
            ps.setObject(5, reportToCreate.createdAt());
            ps.setBoolean(6, reportToCreate.violation1());
            ps.setBoolean(7, reportToCreate.violation2());
            ps.setBoolean(8, reportToCreate.violation3());
            ps.setBoolean(9, reportToCreate.violation4());
            ps.setObject(10, reportToCreate.chatId(), java.sql.Types.BIGINT);
            return ps;
        }, keyHolder);

        return Objects.requireNonNull(keyHolder.getKey()).intValue();
    }

    @Override
    public List<ReportDetailDto> getReportsByReportedId(int reportedId) {
        String sql = """
        SELECT id, reporter_id, report_message, status, created_at,
               violation_1, violation_2, violation_3, violation_4,
               chat_id
          FROM report
         WHERE reported_id = ?
         ORDER BY created_at DESC
            """;
        return jdbc.query(sql, ps -> ps.setInt(1, reportedId), (rs, rn) -> {
            List<Integer> violations = new ArrayList<>();
            if (rs.getBoolean("violation_1")) {
                violations.add(1);
            }
            if (rs.getBoolean("violation_2")) {
                violations.add(2);
            }
            if (rs.getBoolean("violation_3")) {
                violations.add(3);
            }
            if (rs.getBoolean("violation_4")) {
                violations.add(4);
            }
            return new ReportDetailDto(
                rs.getInt("id"),
                rs.getInt("reporter_id"),
                rs.getString("report_message"),
                ReportStatus.valueOf(rs.getString("status")),
                rs.getTimestamp("created_at").toLocalDateTime(),
                violations,
                rs.getLong("chat_id")
            );
        });
    }

    @Override
    public List<ChatMessage> findLastMessagesByReportId(int reportId, int limit) {
        String sql = """
        SELECT m.sender_id, m.content, m.timestamp, m.type, m.offer_amount, m.stripe_url,
               c.user1_id, c.user2_id, c.article_id
        FROM report r
        JOIN chat c ON (c.user1_id = r.reported_id OR c.user2_id = r.reported_id)
        JOIN message m ON m.chat_id = c.id
        WHERE r.id = ?
        ORDER BY m.timestamp DESC
        LIMIT ?
        """;

        return jdbc.query(sql, new Object[]{reportId, limit}, (rs, rowNum) -> {
            ChatMessage m = new ChatMessage();
            m.setSenderId(rs.getLong("sender_id"));
            Long user1 = rs.getLong("user1_id");
            Long user2 = rs.getLong("user2_id");
            Long sender = rs.getLong("sender_id");
            m.setRecipientId(sender.equals(user1) ? user2 : user1);
            m.setArticleId(rs.getLong("article_id"));
            m.setContent(rs.getString("content"));
            m.setTimestamp(rs.getTimestamp("timestamp").toLocalDateTime());
            m.setType(rs.getString("type"));
            m.setOfferAmount(rs.getObject("offer_amount") != null ? rs.getDouble("offer_amount") : null);
            m.setStripeUrl(rs.getString("stripe_url"));
            return m;
        });
    }


}
