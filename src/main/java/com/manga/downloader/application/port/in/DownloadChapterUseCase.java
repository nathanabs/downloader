package com.manga.downloader.application.port.in;

import java.util.List;

public interface DownloadChapterUseCase {
    List<String> downloadChapter(String chapterUrl);
}
