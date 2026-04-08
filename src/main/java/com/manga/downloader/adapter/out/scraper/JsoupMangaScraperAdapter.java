package com.manga.downloader.adapter.out.scraper;

import com.manga.downloader.application.port.out.MangaScraperPort;
import com.manga.downloader.domain.exception.ChapterDownloadException;
import com.manga.downloader.domain.model.Chapter;
import com.manga.downloader.domain.model.MangaImage;
import org.jsoup.Connection;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;

import java.io.IOException;
import java.net.URI;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class JsoupMangaScraperAdapter implements MangaScraperPort {

    private static final String USER_AGENT   = "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Safari/537.36";
    private static final String REFERRER     = "https://www.mangakakalot.gg/";
    private static final int    TIMEOUT_MS   = 15_000;
    private static final String IMG_SELECTOR = "div.container-chapter-reader img";

    @Override
    public ScrapedChapter scrapeChapter(Chapter chapter) {
        try {
            Connection.Response res = Jsoup.connect(chapter.sourceUrl())
                    .userAgent(USER_AGENT)
                    .referrer(REFERRER)
                    .timeout(TIMEOUT_MS)
                    .followRedirects(true)
                    .header("Accept", "text/html,application/xhtml+xml,application/xml;q=0.9,image/avif,image/webp,image/apng,*/*;q=0.8")
                    .header("Accept-Language", "en-US,en;q=0.9")
                    .header("Accept-Encoding", "gzip, deflate, br")
                    .header("Connection", "keep-alive")
                    .header("Upgrade-Insecure-Requests", "1")
                    .header("Sec-Fetch-Dest", "document")
                    .header("Sec-Fetch-Mode", "navigate")
                    .header("Sec-Fetch-Site", "none")
                    .header("Sec-Fetch-User", "?1")
                    .header("Cache-Control", "max-age=0")
                    .execute();

            Document doc = res.parse();
            Map<String, String> cookies = res.cookies();

            Elements images = doc.select(IMG_SELECTOR);
            System.out.println("Imagens encontradas: " + images.size());

            List<MangaImage> mangaImages = new ArrayList<>();
            for (Element img : images) {
                String imgUrl = img.hasAttr("src") ? img.absUrl("src") : img.absUrl("data-src");
                if (imgUrl.isEmpty() || !imgUrl.contains(chapter.manga().name())) continue;

                String fileName = Paths.get(URI.create(imgUrl).getPath()).getFileName().toString();
                mangaImages.add(new MangaImage(imgUrl, fileName));
            }

            return new ScrapedChapter(mangaImages, cookies);

        } catch (IOException e) {
            throw new ChapterDownloadException("Erro ao buscar capítulo: " + e.getMessage(), e);
        }
    }
}
