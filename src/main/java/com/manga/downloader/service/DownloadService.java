package com.manga.downloader.service;

import org.jsoup.Connection;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Service
public class DownloadService {

    private static final String DOWNLOAD_DIR = "downloads/";


    public List<String> downloadChapterImages(String url) {
        String mangaName = url.split("/")[4];
        String chapterName = url.substring(url.lastIndexOf("/") + 1);
        List<String> savedFiles = new ArrayList<>();
        try {
            // Faz a primeira request para pegar o HTML + cookies de sessão
            Connection.Response res = Jsoup.connect(url)
                    .userAgent("Mozilla/5.0 (Windows NT 10.0; Win64; x64)")
                    .referrer("https://www.mangakakalot.gg/")
                    .timeout(15_000)
                    .execute();

            Document doc = res.parse();
            Map<String, String> cookies = res.cookies();

            // Seleciona imagens (ajuste o seletor se necessário)
            Elements images = doc.select("div.container-chapter-reader img");
            System.out.println("Imagens encontradas: " + images.size());

            // Cria a pasta do capítulo
            String chapterFolder = DOWNLOAD_DIR + "/" + mangaName + "/" + chapterName;
            Files.createDirectories(Paths.get(chapterFolder));

            for (Element img : images) {

                String imgUrl = img.hasAttr("src") ? img.absUrl("src") : img.absUrl("data-src");
                if (imgUrl.isEmpty() || !imgUrl.contains(mangaName)) continue;

                System.out.println("Baixando imagem: " + imgUrl);

                String fileName = Paths.get(new URL(imgUrl).getPath()).getFileName().toString();
                Path filePath = Paths.get(chapterFolder, fileName);

                HttpURLConnection conn = (HttpURLConnection) new URL(imgUrl).openConnection();
                conn.setRequestProperty("Referer", "https://www.mangakakalot.gg/");
                conn.setRequestProperty("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64)");
                conn.setRequestProperty("Accept", "image/avif,image/webp,image/apng,image/*,*/*;q=0.8");
                conn.setRequestProperty("Accept-Language", "en-US,en;q=0.9");
                conn.setRequestProperty("Connection", "keep-alive");

                // Adiciona cookies de sessão
                if (!cookies.isEmpty()) {
                    String cookieHeader = cookies.entrySet()
                            .stream()
                            .map(e -> e.getKey() + "=" + e.getValue())
                            .collect(Collectors.joining("; "));
                    conn.setRequestProperty("Cookie", cookieHeader);
                }

                int status = conn.getResponseCode();
                System.out.println("Status HTTP: " + status);

                if (status == HttpURLConnection.HTTP_OK) {
                    try (InputStream in = conn.getInputStream()) {
                        Files.copy(in, filePath, StandardCopyOption.REPLACE_EXISTING);
                        savedFiles.add(filePath.toString());
                    }
                } else {
                    System.err.println("Falha ao baixar imagem: " + imgUrl);
                }
            }

        } catch (IOException e) {
            throw new RuntimeException("Erro ao baixar capítulo: " + e.getMessage(), e);
        }
        return savedFiles;
    }

    private String extractChapterIdentifier(String url) {
        // Regex para capturar "chapter-XX" da URL
        Pattern pattern = Pattern.compile("(chapter-\\d+)");
        Matcher matcher = pattern.matcher(url);
        if (matcher.find()) {
            return matcher.group(1);
        }
        throw new IllegalArgumentException("Não foi possível extrair o capítulo da URL: " + url);
    }
}
