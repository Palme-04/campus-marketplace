package at.ac.tuwien.sepr.groupphase.backend.repository;

import java.util.List;

public interface ArticleImageDao {

    void save(int articleId, String url);

    List<String> findByArticleId(int articleId);

    void deleteByFilename(String filename);
}

