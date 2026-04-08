package com.manga.downloader.domain.exception;

public class InvalidChapterUrlException extends RuntimeException {
    public InvalidChapterUrlException(String message) {
        super(message);
    }
}
