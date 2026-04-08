package com.manga.downloader.infrastructure.config;

import com.manga.downloader.adapter.out.scraper.JsoupMangaScraperAdapter;
import com.manga.downloader.adapter.out.storage.LocalFileStorageAdapter;
import com.manga.downloader.application.port.in.DownloadChapterUseCase;
import com.manga.downloader.application.port.out.ImageStoragePort;
import com.manga.downloader.application.port.out.MangaScraperPort;
import com.manga.downloader.application.usecase.DownloadChapterUseCaseImpl;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ApplicationConfig {

    @Bean
    public MangaScraperPort mangaScraperPort() {
        return new JsoupMangaScraperAdapter();
    }

    @Bean
    public ImageStoragePort imageStoragePort() {
        return new LocalFileStorageAdapter();
    }

    @Bean
    public DownloadChapterUseCase downloadChapterUseCase(MangaScraperPort scraperPort, ImageStoragePort storagePort) {
        return new DownloadChapterUseCaseImpl(scraperPort, storagePort);
    }
}
