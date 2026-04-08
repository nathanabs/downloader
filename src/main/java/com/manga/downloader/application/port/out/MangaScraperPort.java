package com.manga.downloader.application.port.out;

import com.manga.downloader.domain.model.Chapter;
import com.manga.downloader.domain.model.MangaImage;

import java.util.List;
import java.util.Map;

public interface MangaScraperPort {
    ScrapedChapter scrapeChapter(Chapter chapter);

    record ScrapedChapter(List<MangaImage> images, Map<String, String> sessionCookies) {}
}
