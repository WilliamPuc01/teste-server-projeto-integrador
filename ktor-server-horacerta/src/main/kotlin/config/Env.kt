package config

fun env(name: String, default: String): String =
    System.getenv(name) ?: default