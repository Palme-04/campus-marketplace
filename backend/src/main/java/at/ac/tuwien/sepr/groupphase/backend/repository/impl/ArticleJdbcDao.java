package at.ac.tuwien.sepr.groupphase.backend.repository.impl;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ArticleCategories;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ArticleCreateDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ArticleDetailDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ArticleSearchDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ArticleStatus;
import at.ac.tuwien.sepr.groupphase.backend.entity.Article;
import at.ac.tuwien.sepr.groupphase.backend.exception.NotFoundException;
import at.ac.tuwien.sepr.groupphase.backend.repository.ArticleDao;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Repository
public class ArticleJdbcDao implements ArticleDao {

    private static final String TABLE_NAME = "article";

    private static final String SQL_SELECT_BY_ID =
        "SELECT * FROM " + TABLE_NAME
            + " WHERE ID = :id";

    private static final String SQL_DELETE_BY_ID =
        "DELETE FROM " + TABLE_NAME
            + " WHERE id = :id";

    private static final String SQL_SELECT_BY_SELLER_ID =
        "SELECT * FROM " + TABLE_NAME
            + " WHERE seller_id = :seller_id";

    private static final String SQL_SELECT_SEARCH =
        "SELECT * FROM " + TABLE_NAME + " "
            + """
            WHERE (
            :searchTerm IS NULL
            OR title LIKE :searchTerm
            OR description LIKE :searchTerm
            )
            AND (:minPrice IS NULL OR price >= :minPrice)
            AND (:maxPrice IS NULL OR price <= :maxPrice)
            AND (:category IS NULL OR category = :category)
            ORDER BY created_at DESC
            """;

    private static final String SQL_CREATE =
        "INSERT INTO " + TABLE_NAME
            + "(title, description, price, created_at, status, category, seller_id)"
            + " VALUES(:title, :description, :price, :created_at, :status, :category, :seller_id)";

    private static final String SQL_UPDATE =
        "UPDATE " + TABLE_NAME
            + """
              SET title = :title,
                  description = :description,
                  price = :price,
                  created_at = :created_at,
                  status = :status,
                  seller_id = :seller_id,
                  category = :category
              WHERE id = :id
          """;

    private static final String SQL_SELECT_SEARCH_LIMIT_CLAUSE = " LIMIT :limit";

    private final JdbcClient jdbcClient;

    @Autowired
    public ArticleJdbcDao(JdbcClient jdbcClient) {
        this.jdbcClient = jdbcClient;
    }


    @Override
    public Article getById(int id) {
        List<Article> articles = jdbcClient
            .sql(SQL_SELECT_BY_ID)
            .param("id", id)
            .query(this::mapRow)
            .list();

        if (articles.isEmpty()) {
            throw new NotFoundException("No article with ID %d found".formatted(id));
        }
        if (articles.size() > 1) {
            // This should never happen!!
            throw new IllegalStateException("Too many articles with ID %d found".formatted(id));
        }

        return articles.getFirst();
    }

    @Override
    public Article deleteById(int id) {
        Article deletedArticle = getById(id);

        int rowsAffected = jdbcClient
            .sql(SQL_DELETE_BY_ID)
            .param("id", id)
            .update();

        if (rowsAffected < 1) {
            throw new NotFoundException("No article with ID %d found".formatted(id));
        }
        return deletedArticle;
    }

    @Override
    public List<Article> getAllBySellerId(int sellerId) {
        List<Article> articles = jdbcClient
            .sql(SQL_SELECT_BY_SELLER_ID)
            .param("seller_id", sellerId)
            .query(this::mapRow)
            .list();

        if (articles.isEmpty()) {
            throw new NotFoundException("No article with ID %d found".formatted(sellerId));
        }

        return articles;
    }



    @Override
    public List<Article> search(ArticleSearchDto searchParams) {

        Map<String, Object> params = new HashMap<>();
        params.put("searchTerm", "%" + searchParams.searchTerm() + "%");
        params.put("minPrice", searchParams.minPrice());
        params.put("maxPrice", searchParams.maxPrice());
        params.put("category", searchParams.category());

        String query = SQL_SELECT_SEARCH;

        Integer limit = searchParams.limit();
        if (limit != null) {
            query += SQL_SELECT_SEARCH_LIMIT_CLAUSE;
            params.put("limit", limit);
        }

        List<Article> articles = jdbcClient
            .sql(query)
            .params(params)
            .query(this::mapRow)
            .list();

        return articles;
    }



    @Override
    public Article create(ArticleCreateDto articleToCreate) {

        KeyHolder keyHolder = new GeneratedKeyHolder();

        jdbcClient
            .sql(SQL_CREATE)
            .param("title", articleToCreate.title())
            .param("description", articleToCreate.description())
            .param("price", articleToCreate.price())
            .param("created_at", articleToCreate.createdAt())
            .param("status", articleToCreate.status().toString())
            .param("category", articleToCreate.category().toString())
            .param("seller_id", articleToCreate.sellerId())
            .update(keyHolder);

        Integer generatedId = keyHolder.getKey() != null ? keyHolder.getKey().intValue() : null;

        if (generatedId == null) {
            throw new IllegalStateException("Failed to retrieve generated ID for Article creation.");
        }

        return new Article(
            generatedId,
            articleToCreate.title(),
            articleToCreate.description(),
            articleToCreate.price(),
            articleToCreate.createdAt(),
            articleToCreate.status(),
            articleToCreate.category(),
            articleToCreate.sellerId()
        );
    }

    @Override
    public Article update(ArticleDetailDto articleToUpdate) {
        int updated = jdbcClient
            .sql(SQL_UPDATE)
            .param("id", articleToUpdate.id())
            .param("title", articleToUpdate.title())
            .param("description", articleToUpdate.description())
            .param("price", articleToUpdate.price())
            .param("created_at", articleToUpdate.createdAt())
            .param("status", articleToUpdate.status().toString())
            .param("category", articleToUpdate.category().toString())
            .param("seller_id", articleToUpdate.seller() != null ? articleToUpdate.seller().id() : null)
            .update();

        if (updated == 0) {
            throw new NotFoundException("Could not update article with ID " + articleToUpdate.id() + ", because it does not exist");
        }

        return new Article(
            articleToUpdate.id(),
            articleToUpdate.title(),
            articleToUpdate.description(),
            articleToUpdate.price(),
            articleToUpdate.createdAt(),
            articleToUpdate.status(),
            articleToUpdate.category(),
            articleToUpdate.seller() != null ? articleToUpdate.seller().id() : null
        );
    }

    private Article mapRow(ResultSet result, int rownum) throws SQLException {
        return new Article(
            result.getInt("id"),
            result.getString("title"),
            result.getString("description"),
            result.getDouble("price"),
            result.getTimestamp("created_at").toLocalDateTime(),
            ArticleStatus.valueOf(result.getString("status")),
            ArticleCategories.valueOf(result.getString("category")),
            result.getInt("seller_id"));
    }
}
