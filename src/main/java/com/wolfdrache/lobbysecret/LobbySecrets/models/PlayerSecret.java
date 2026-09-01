package com.wolfdrache.lobbysecret.LobbySecrets.models;
import java.util.List;

public record PlayerSecret(
    List<LobbySecretData> foundSecrets
) { }
