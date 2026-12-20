package com.starseekstudios.mysticore.resourcepack;

import com.starseekstudios.mysticore.Constants;
import com.starseekstudios.mysticore.platform.Services;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import org.jetbrains.annotations.Nullable;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.util.Optional;
import java.util.concurrent.Executors;

/**
 * Minimal read-only web server purely for hosting resource packs.
 * Serves each pack at /<sha1>.zip from memory, and nothing else.
 */
public final class ResourcePackServer {

    private static @Nullable HttpServer server;

    private ResourcePackServer() {}

    public static synchronized void start() {
        ResourcePackConfig.Settings settings = ResourcePackConfig.get();
        if (!settings.enabled || server != null) {
            return;
        }
        if (baseUrl().isEmpty()) {
            Constants.LOG.warn(
                    "Resource packs are enabled but publicUrl is not set in resource-packs.yml; not serving them"
            );
            return;
        }
        try {
            HttpServer s = HttpServer.create(new InetSocketAddress(settings.bindAddress, settings.port), 0);
            s.createContext("/", ResourcePackServer::handle);
            // Two threads for small zips, and limits load from junk requests, if any.
            // These are Daemon threads, but the JDK dispatcher thread isn't, so stop() still
            // needs calling on shutdown.
            s.setExecutor(Executors.newFixedThreadPool(2, runnable -> {
                Thread thread = new Thread(runnable, "MystiCore resource pack server");
                thread.setDaemon(true);
                return thread;
            }));
            s.start();
            server = s;
            Constants.LOG.info(
                    "Serving resource packs on {}:{} as {}",
                    settings.bindAddress,
                    settings.port,
                    baseUrl().orElseThrow()
            );
        } catch (IOException e) {
            Constants.LOG.error("Could not start the resource pack server on port {}", settings.port, e);
        }
    }

    public static synchronized void stop() {
        if (server != null) {
            Constants.LOG.info("Stopping resource pack server");
            server.stop(0);
            server = null;
        }
    }

    public static Optional<String> url(RegisteredPack pack) {
        if (server == null) {
            return Optional.empty();
        }
        return baseUrl().map(base -> base + "/" + pack.sha1() + ".zip");
    }

    private static Optional<String> baseUrl() {
        ResourcePackConfig.Settings settings = ResourcePackConfig.get();
        if (!settings.publicUrl.isBlank()) {
            return Optional.of(settings.publicUrl.strip().replaceAll("/+$", ""));
        }
        if (Services.PLATFORM.isDevelopmentEnvironment()) {
            return Optional.of("http://localhost:" + settings.port);
        }
        return Optional.empty();
    }

    private static void handle(HttpExchange exchange) throws IOException {
        try (exchange) {
            String method = exchange.getRequestMethod();
            if (!method.equals("GET") && !method.equals("HEAD")) {
                exchange.sendResponseHeaders(405, -1);
                return;
            }
            Optional<RegisteredPack> pack = find(exchange.getRequestURI().getPath());
            if (pack.isEmpty()) {
                exchange.sendResponseHeaders(404, -1);
                return;
            }
            exchange.getResponseHeaders().set("Content-Type", "application/zip");
            if (method.equals("HEAD")) {
                exchange.sendResponseHeaders(200, -1);
                return;
            }
            byte[] data = pack.get().data();
            exchange.sendResponseHeaders(200, data.length);
            exchange.getResponseBody().write(data);
        }
    }

    private static Optional<RegisteredPack> find(String path) {
        return ResourcePacks.all()
                .stream()
                .filter(pack -> path.equals("/" + pack.sha1() + ".zip"))
                .findFirst();
    }

}
