package at.ac.tuwien.sepr.groupphase.backend.repository.impl;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ArticleCategory;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ArticleDetailDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ArticleSearchDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ArticleStatus;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ArticleUpdateDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ArticleSearchResultDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.Article;
import at.ac.tuwien.sepr.groupphase.backend.exception.NotFoundException;
import at.ac.tuwien.sepr.groupphase.backend.repository.ArticleDao;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

@Repository
public class ArticleJdbcDao implements ArticleDao {

    private final JdbcTemplate jdbcTemplate;
    private final JdbcClient jdbcClient;

    public ArticleJdbcDao(JdbcTemplate jdbcTemplate, JdbcClient jdbcClient) {
        this.jdbcTemplate = jdbcTemplate;
        this.jdbcClient = jdbcClient;
    }

    @Override
    public Article getById(int id) {
        String sql = "SELECT * FROM article WHERE id = ?";
        List<Article> results = jdbcTemplate.query(sql, this::mapRow, id);

        if (results.isEmpty()) {
            throw new NotFoundException("No article found with id: " + id);
        }

        return results.get(0);
    }

    @Override
    public Article deleteById(int id) {
        Article toDelete = getById(id);

        String sql = "DELETE FROM article WHERE id = ?";
        int affected = jdbcTemplate.update(sql, id);

        if (affected < 1) {
            throw new NotFoundException("Failed to delete article with id: " + id);
        }

        return toDelete;
    }

    @Override
    public List<Article> getAllBySellerId(int sellerId) {
        String sql = "SELECT * FROM article WHERE seller_id = ?";
        return jdbcTemplate.query(sql, this::mapRow, sellerId);
    }

    @Override
    public ArticleSearchResultDto search(ArticleSearchDto searchParams, boolean includeInactiveUsers) {
        final StringBuilder sqlStart = new StringBuilder("SELECT * FROM article WHERE 1=1");
        final StringBuilder sqlCountStart = new StringBuilder("SELECT COUNT(*) FROM article WHERE 1=1");
        StringBuilder sqlFinal = new StringBuilder();

        Map<String, Object> args = new HashMap<>();

        // tokenize searchTerm (nach Leerzeichen)
        if (searchParams.searchTerm() != null && !searchParams.searchTerm().isBlank()) {
            String[] tokens = searchParams.searchTerm().trim().split("\\s+");
            for (int i = 0; i < tokens.length; i++) {
                String token = tokens[i].toLowerCase();
                sqlFinal.append(" AND (LOWER(title) LIKE :title" + i + " OR LOWER(description) LIKE :description" + i + ""
                    + " OR SOUNDEX(title) = SOUNDEX(:title" + i + ") OR SOUNDEX(description) = SOUNDEX(:description" + i + "))");

                String likePattern = "%" + token.toLowerCase() + "%";
                args.put("title" + i, likePattern);
                args.put("description" + i, likePattern);
            }
        }

        // price
        if (searchParams.minPrice() >= 0) {
            sqlFinal.append(" AND price >= :minPrice");

            args.put("minPrice", searchParams.minPrice());
        }
        if (searchParams.maxPrice() >= 0) {
            sqlFinal.append(" AND price <= :maxPrice");

            args.put("maxPrice", searchParams.maxPrice());
        }

        // categories
        if (searchParams.categories() != null && searchParams.categories().length > 0) {
            sqlFinal.append(" AND (");
            for (int i = 0; i < searchParams.categories().length; i++) {
                if (i > 0) {
                    sqlFinal.append(" OR ");
                }
                sqlFinal.append("category = :category" + i);

                args.put("category" + i, searchParams.categories()[i].name());
            }
            sqlFinal.append(")");
        }

        // filter sold articles
        if (searchParams.doNotShowSold()) {
            sqlFinal.append(" AND status != :status");
            args.put("status", "SOLD");
        }

        // filter by seller
        if (searchParams.filterBySeller()) {
            sqlFinal.append(" AND seller_id = :sellerId");
            args.put("sellerId", searchParams.sellerId());
        }

        // Filter inactive users
        if (!includeInactiveUsers) {
            sqlFinal.append(" AND seller_id IN (SELECT id FROM app_user WHERE status = 'ACTIVE')");
        }

        // get total number of articles for pagination
        StringBuilder sqlCount = sqlCountStart.append(sqlFinal);
        int totalNumberOfArticles = jdbcClient
            .sql(sqlCount.toString())
            .params(args)
            .query(Integer.class)
            .single();

        // order by
        String[] allowedSortBy = {"price", "created_at"};
        if (Arrays.asList(allowedSortBy).contains(searchParams.sortBy())) {
            sqlFinal.append(" ORDER BY ");
            sqlFinal.append(searchParams.sortBy() + " ");
            if (searchParams.sortOrder().equals("asc")) {
                sqlFinal.append("ASC");
            } else if (searchParams.sortOrder().equals("desc")) {
                sqlFinal.append("DESC");
            }  else {
                throw new IllegalArgumentException("Invalid sort order: " + searchParams.sortOrder());
            }
        } else {
            throw new IllegalArgumentException("Invalid sort by argument: " + searchParams.sortOrder());
        }

        // pagination
        if (searchParams.pageSize() > 0 && searchParams.page() >= 0) {
            sqlFinal.append(" LIMIT :limit OFFSET :offset");
            args.put("limit", searchParams.pageSize());
            args.put("offset", searchParams.page() * searchParams.pageSize());
        } else if (searchParams.pageSize() < -1) {
            throw new IllegalArgumentException("Invalid pageSize or page argument: " + searchParams.pageSize() + " " + searchParams.page());
        }

        //get total number of articles for pagination
        StringBuilder sql = sqlStart.append(sqlFinal);
        List<Article> articles = jdbcClient
            .sql(sql.toString())
            .params(args)
            .query(this::mapRow)
            .list();

        return new ArticleSearchResultDto(articles, totalNumberOfArticles);
    }



    @Override
    public int create(String title, String description, Double price, LocalDateTime createdAt, ArticleStatus status, ArticleCategory category, int sellerId) {
        String sql = """
        INSERT INTO article (title, description, price, created_at, status, category, seller_id)
        VALUES (?, ?, ?, ?, ?, ?, ?)
            """;

        KeyHolder keyHolder = new GeneratedKeyHolder();

        jdbcTemplate.update(con -> {
            PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, title);
            ps.setString(2, description);
            ps.setDouble(3, price);
            ps.setObject(4, createdAt);
            ps.setString(5, status.name());
            ps.setString(6, category.name());
            ps.setInt(7, sellerId);
            return ps;
        }, keyHolder);

        return Objects.requireNonNull(keyHolder.getKey()).intValue();
    }


    @Override
    public Article update(ArticleUpdateDto dto) {
        String sql = """
            UPDATE article
            SET title = ?, description = ?, price = ?, status = ?, category = ?
            WHERE id = ?
            """;

        int affected = jdbcTemplate.update(sql,
            dto.title(),
            dto.description(),
            dto.price(),
            dto.status().name(),
            dto.category().name(),
            dto.id()
        );

        if (affected < 1) {
            throw new NotFoundException("Failed to update article with id: " + dto.id());
        }

        return getById(dto.id());
    }

    @Override
    public Article update(ArticleDetailDto dto) {
        return null;
    }

    @Override
    public List<Article> getAll(boolean includeInactiveUsers) {
        String sql = includeInactiveUsers
            ? "SELECT * FROM article"
            : "SELECT a.* FROM article a JOIN app_user u ON a.seller_id = u.id WHERE u.status = 'ACTIVE'";
        return jdbcTemplate.query(sql, this::mapRow);
    }

    public List<Article> getAllFromUser(int userId) {

        String sql = "SELECT * FROM article WHERE seller_id = ?";

        return jdbcTemplate.query(sql, this::mapRow, userId);
    }

    @Override
    public void updateStatusById(int id, ArticleStatus status) {
        String sql = """
            UPDATE article
            SET status = ?
            WHERE id = ?
            """;

        int affected = jdbcTemplate.update(sql,
            status.name(),
            id
        );

        if (affected < 1) {
            throw new NotFoundException("Failed to update article with id: " + id);
        }
    }

    private Article mapRow(ResultSet rs, int rowNum) throws SQLException {
        return new Article(
            rs.getInt("id"),
            rs.getString("title"),
            rs.getString("description"),
            rs.getDouble("price"),
            rs.getTimestamp("created_at").toLocalDateTime(),
            ArticleStatus.valueOf(rs.getString("status")),
            ArticleCategory.valueOf(rs.getString("category")),
            rs.getInt("seller_id")
        );
    }

    @Override
    public List<Article> getAllPurchasedByUser(int buyerId) {
        String sql = """
            SELECT a.id, a.title, a.description, p.amount AS price, p.paid_at as created_at, a.status, a.category, a.seller_id
            FROM article a
            JOIN payment p ON a.id = p.article_id
            WHERE p.buyer_id = ?
            """;
        return jdbcTemplate.query(sql, this::mapRow, buyerId);
    }

    public Optional<Long> findSellerIdByArticleId(Long articleId) {
        String sql = "SELECT seller_id FROM article WHERE id = ?";
        try {
            return Optional.ofNullable(jdbcTemplate.queryForObject(sql, Long.class, articleId));
        } catch (EmptyResultDataAccessException e) {
            return Optional.empty();
        }
    }

}
