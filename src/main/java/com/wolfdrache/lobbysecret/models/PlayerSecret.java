package com.wolfdrache.lobbysecret.models;
import java.util.List;

public record PlayerSecret(
    List<LobbySecretData> foundSecrets
) { }
