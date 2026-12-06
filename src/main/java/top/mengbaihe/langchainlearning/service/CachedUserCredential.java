package top.mengbaihe.langchainlearning.service;

/** Minimal credential record used only by the short-lived login lookup cache. */
public record CachedUserCredential(Long id, String username, String passwordHash) { }
