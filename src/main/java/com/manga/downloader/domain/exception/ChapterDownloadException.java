package com.manga.downloader.domain.exception;

public class ChapterDownloadException extends RuntimeException {
    public ChapterDownloadException(String message, Throwable cause) {
        super(message, cause);
    }
}
