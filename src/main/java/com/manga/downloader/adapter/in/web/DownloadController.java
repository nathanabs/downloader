package com.manga.downloader.adapter.in.web;

import com.manga.downloader.application.port.in.DownloadChapterUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/download")
@RequiredArgsConstructor
public class DownloadController {

    private final DownloadChapterUseCase downloadChapterUseCase;

    @GetMapping
    public ResponseEntity<String> download(@RequestParam String url) {
        downloadChapterUseCase.downloadChapter(url);
        return ResponseEntity.status(200).build();
    }
}
