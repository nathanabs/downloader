package com.manga.downloader.application.port.out;

import com.manga.downloader.domain.model.Chapter;
import com.manga.downloader.domain.model.MangaImage;

import java.util.Map;

public interface ImageStoragePort {
    String save(Chapter chapter, MangaImage image, Map<String, String> sessionCookies);
}
