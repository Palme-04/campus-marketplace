package at.ac.tuwien.sepr.groupphase.backend.service;

import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

public interface ArticleImageService {

    List<String> saveImages(int articleId, List<MultipartFile> images) throws IOException;

    void deleteImage(String filename) throws IOException;
}

