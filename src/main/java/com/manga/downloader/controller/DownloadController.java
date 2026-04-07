package com.manga.downloader.controller;

import com.manga.downloader.service.DownloadService;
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

    private final DownloadService service;

    @GetMapping
    public ResponseEntity<String> download(@RequestParam String url) throws Exception {


        service.downloadChapterImages(url);

        return ResponseEntity.status(200).build();
    }

}
