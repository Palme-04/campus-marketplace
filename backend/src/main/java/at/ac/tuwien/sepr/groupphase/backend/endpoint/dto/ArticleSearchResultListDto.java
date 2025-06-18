package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto;


import java.util.List;

public class ArticleSearchResultListDto {
    List<ArticleListDto> articles;
    int totalCount;

    public ArticleSearchResultListDto(List<ArticleListDto> articles, int totalCount) {
        this.articles = articles;
        this.totalCount = totalCount;
    }

    public List<ArticleListDto> getArticles() {
        return articles;
    }

    public int getTotalCount() {
        return totalCount;
    }

}
