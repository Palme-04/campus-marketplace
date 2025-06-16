package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto;

import at.ac.tuwien.sepr.groupphase.backend.entity.Article;

import java.util.List;

public class ArticleSearchResultDto {
    private List<Article> articles;
    private int totalCount;

    public ArticleSearchResultDto(List<Article> articles, int totalCount) {
        this.articles = articles;
        this.totalCount = totalCount;
    }

    public List<Article> getArticles() {
        return articles;
    }

    public int getTotalCount() {
        return totalCount;
    }
}