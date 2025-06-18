package at.ac.tuwien.sepr.groupphase.backend.repository.impl;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ReportCreateDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ReportDetailDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ReportListEntryDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ReportSingleUpdateDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ReportStatus;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ReportUpdateDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.ChatMessage;
import at.ac.tuwien.sepr.groupphase.backend.repository.ReportDao;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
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

    private static final Logger LOGGER = LoggerFactory.getLogger(ReportJdbcDao.class);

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
                   MAX(violationInappropriateContent) AS has_violation_1,
                   MAX(violationFraudulentActivity) AS has_violation_2,
                   MAX(violationHarassmentSpam) AS has_violation_3,
                   MAX(violationProhibitedItems) AS has_violation_4,
                   LISTAGG(CAST(COALESCE(article_id, 0) AS VARCHAR), ',') AS article_ids
            FROM report
            GROUP BY reported_id
            ORDER BY MAX(created_at) DESC
            """;
        return jdbc.query(sql, (rs, rn) -> {
            List<String> violations = new ArrayList<>();
            if (rs.getBoolean("has_violation_1")) {
                violations.add("Inappropriate Content");
            }
            if (rs.getBoolean("has_violation_2")) {
                violations.add("Fraudulent Activity");
            }
            if (rs.getBoolean("has_violation_3")) {
                violations.add("Harassment / Spam");
            }
            if (rs.getBoolean("has_violation_4")) {
                violations.add("Prohibited Items");
            }

            List<Integer> articleIds = new ArrayList<>();
            String articleIdsRaw = rs.getString("article_ids");
            if (articleIdsRaw != null && !articleIdsRaw.isBlank()) {
                for (String s : articleIdsRaw.split(",")) {
                    try {
                        int id = Integer.parseInt(s.trim());
                        if (id != 0) {
                            articleIds.add(id);
                        }
                    } catch (NumberFormatException ex) {
                        LOGGER.warn("Invalid article ID in report: {}", s, ex);
                    }
                }
            }

            return new ReportListEntryDto(
                rs.getInt("reported_id"),
                rs.getLong("report_count"),
                ReportStatus.valueOf(rs.getString("status")),
                violations,
                articleIds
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
            INSERT INTO report (reported_id, reporter_id, report_message, status, created_at, chat_id, violationInappropriateContent, violationFraudulentActivity, violationHarassmentSpam, violationProhibitedItems, article_id)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
            """;

        KeyHolder keyHolder = new GeneratedKeyHolder();

        jdbc.update(con -> {
            PreparedStatement ps = con.prepareStatement(sql, new String[]{"ID"});
            ps.setInt(1, reportToCreate.reportedId());
            ps.setInt(2, reportToCreate.reporterId());
            ps.setString(3, reportToCreate.reportMessage());
            ps.setObject(4, reportToCreate.status().name());
            ps.setObject(5, reportToCreate.createdAt());
            ps.setObject(6, reportToCreate.chatId(), java.sql.Types.BIGINT);
            ps.setBoolean(7, reportToCreate.violationInappropriateContent());
            ps.setBoolean(8, reportToCreate.violationFraudulentActivity());
            ps.setBoolean(9, reportToCreate.violationHarassmentSpam());
            ps.setBoolean(10, reportToCreate.violationProhibitedItems());
            if (reportToCreate.articleId() != null) {
                ps.setInt(11, reportToCreate.articleId());
            } else {
                ps.setNull(11, java.sql.Types.BIGINT);
            }
            return ps;
        }, keyHolder);

        return Objects.requireNonNull(keyHolder.getKey()).intValue();
    }

    @Override
    public List<ReportDetailDto> getReportsByReportedId(int reportedId) {
        String sql = """
        SELECT id, reporter_id, report_message, status, created_at,
               chat_id, violationInappropriateContent, violationFraudulentActivity, violationHarassmentSpam, violationProhibitedItems, article_id
          FROM report
         WHERE reported_id = ?
         ORDER BY created_at DESC
            """;
        return jdbc.query(sql, ps -> ps.setInt(1, reportedId), (rs, rn) -> {
            List<String> violations = new ArrayList<>();
            if (rs.getBoolean("violationInappropriateContent")) {
                violations.add("Inappropriate Content");
            }
            if (rs.getBoolean("violationFraudulentActivity")) {
                violations.add("Fraudulent Activity");
            }
            if (rs.getBoolean("violationHarassmentSpam")) {
                violations.add("Harassment / Spam");
            }
            if (rs.getBoolean("violationProhibitedItems")) {
                violations.add("Prohibited Items");
            }
            return new ReportDetailDto(
                rs.getInt("id"),
                rs.getInt("reporter_id"),
                rs.getString("report_message"),
                ReportStatus.valueOf(rs.getString("status")),
                rs.getTimestamp("created_at").toLocalDateTime(),
                rs.getLong("chat_id"),
                violations,
                rs.getObject("article_id", Integer.class)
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
