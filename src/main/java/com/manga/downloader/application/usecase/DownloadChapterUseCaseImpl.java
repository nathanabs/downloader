package com.manga.downloader.application.usecase;

import com.manga.downloader.application.port.in.DownloadChapterUseCase;
import com.manga.downloader.application.port.out.ImageStoragePort;
import com.manga.downloader.application.port.out.MangaScraperPort;
import com.manga.downloader.domain.exception.InvalidChapterUrlException;
import com.manga.downloader.domain.model.Chapter;
import com.manga.downloader.domain.model.Manga;
import com.manga.downloader.domain.model.MangaImage;

import java.util.ArrayList;
import java.util.List;

public class DownloadChapterUseCaseImpl implements DownloadChapterUseCase {

    private final MangaScraperPort scraperPort;
    private final ImageStoragePort storagePort;

    public DownloadChapterUseCaseImpl(MangaScraperPort scraperPort, ImageStoragePort storagePort) {
        this.scraperPort = scraperPort;
        this.storagePort = storagePort;
    }

    @Override
    public List<String> downloadChapter(String chapterUrl) {
        Chapter chapter = parseChapterFromUrl(chapterUrl);

        MangaScraperPort.ScrapedChapter scraped = scraperPort.scrapeChapter(chapter);

        List<String> savedFiles = new ArrayList<>();
        for (MangaImage image : scraped.images()) {
            String savedPath = storagePort.save(chapter, image, scraped.sessionCookies());
            savedFiles.add(savedPath);
        }
        return savedFiles;
    }

    private Chapter parseChapterFromUrl(String chapterUrl) {
        String[] segments = chapterUrl.split("/");
        if (segments.length < 5) {
            throw new InvalidChapterUrlException(
                "Cannot parse manga name from URL (expected at least 5 segments): " + chapterUrl);
        }
        String mangaName = segments[4];
        String chapterSlug = chapterUrl.substring(chapterUrl.lastIndexOf("/") + 1);
        return new Chapter(new Manga(mangaName), chapterSlug, chapterUrl);
    }
}
