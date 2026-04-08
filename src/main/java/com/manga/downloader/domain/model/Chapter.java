package com.manga.downloader.domain.model;

public record Chapter(Manga manga, String slug, String sourceUrl) {}
