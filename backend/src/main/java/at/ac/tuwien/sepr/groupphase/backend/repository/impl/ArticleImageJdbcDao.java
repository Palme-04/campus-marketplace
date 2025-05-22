package at.ac.tuwien.sepr.groupphase.backend.repository.impl;

import at.ac.tuwien.sepr.groupphase.backend.repository.ArticleImageDao;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class ArticleImageJdbcDao implements ArticleImageDao {

    private final JdbcTemplate jdbc;

    public ArticleImageJdbcDao(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public void save(int articleId, String url) {
        String sql = "INSERT INTO article_image (article_id, url) VALUES (?, ?)";
        jdbc.update(sql, articleId, url);
    }

    @Override
    public List<String> findByArticleId(int articleId) {
        String sql = "SELECT url FROM article_image WHERE article_id = ?";
        return jdbc.queryForList(sql, String.class, articleId);
    }

    @Override
    public void deleteByFilename(String filename) {
        String sql = "DELETE FROM article_image WHERE url = ?";
        jdbc.update(sql, filename);
    }
}
