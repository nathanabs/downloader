package com.manga.downloader.adapter.out.storage;

import com.manga.downloader.application.port.out.ImageStoragePort;
import com.manga.downloader.domain.exception.ChapterDownloadException;
import com.manga.downloader.domain.model.Chapter;
import com.manga.downloader.domain.model.MangaImage;

import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Map;
import java.util.stream.Collectors;

public class LocalFileStorageAdapter implements ImageStoragePort {

    private static final String DOWNLOAD_DIR = "downloads/";
    private static final String USER_AGENT   = "Mozilla/5.0 (Windows NT 10.0; Win64; x64)";
    private static final String REFERRER     = "https://www.mangakakalot.gg/";

    @Override
    public String save(Chapter chapter, MangaImage image, Map<String, String> sessionCookies) {
        try {
            String chapterFolder = DOWNLOAD_DIR + "/" + chapter.manga().name() + "/" + chapter.slug();
            Files.createDirectories(Paths.get(chapterFolder));

            Path filePath = Paths.get(chapterFolder, image.fileName());

            System.out.println("Baixando imagem: " + image.imageUrl());

            HttpURLConnection conn = (HttpURLConnection) URI.create(image.imageUrl()).toURL().openConnection();
            conn.setRequestProperty("Referer", REFERRER);
            conn.setRequestProperty("User-Agent", USER_AGENT);
            conn.setRequestProperty("Accept", "image/avif,image/webp,image/apng,image/*,*/*;q=0.8");
            conn.setRequestProperty("Accept-Language", "en-US,en;q=0.9");
            conn.setRequestProperty("Connection", "keep-alive");

            if (!sessionCookies.isEmpty()) {
                String cookieHeader = sessionCookies.entrySet().stream()
                        .map(e -> e.getKey() + "=" + e.getValue())
                        .collect(Collectors.joining("; "));
                conn.setRequestProperty("Cookie", cookieHeader);
            }

            int status = conn.getResponseCode();
            System.out.println("Status HTTP: " + status);

            if (status == HttpURLConnection.HTTP_OK) {
                try (InputStream in = conn.getInputStream()) {
                    Files.copy(in, filePath, StandardCopyOption.REPLACE_EXISTING);
                }
                return filePath.toString();
            } else {
                System.err.println("Falha ao baixar imagem: " + image.imageUrl());
                return "";
            }

        } catch (IOException e) {
            throw new ChapterDownloadException("Erro ao salvar imagem: " + e.getMessage(), e);
        }
    }
}
