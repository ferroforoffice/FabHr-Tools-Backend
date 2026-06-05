package com.fabhr.resumebuilder.service;

import com.fabhr.resumebuilder.exception.BadRequestException;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

import java.net.InetAddress;
import java.net.URI;
import java.util.regex.Pattern;

@Component
public class JobDescriptionUrlFetcher {

    private static final Pattern TAGS = Pattern.compile("<(script|style)[^>]*>[\\s\\S]*?</\\1>", Pattern.CASE_INSENSITIVE);
    private static final Pattern HTML_TAGS = Pattern.compile("<[^>]+>");
    private static final int MIN_USEFUL_CHARS = 120;

    private final RestClient restClient = RestClient.builder().build();

    public String fetchAsPlainText(String url) {
        URI uri = validateUrl(url.trim());
        try {
            String body = restClient.get()
                    .uri(uri)
                    .header(HttpHeaders.USER_AGENT, "FabHR-ResumeBuilder/1.0 (job-description-import)")
                    .header(HttpHeaders.ACCEPT, "text/html,application/xhtml+xml,text/plain;q=0.9,*/*;q=0.8")
                    .retrieve()
                    .body(String.class);
            if (body == null || body.isBlank()) {
                throw new BadRequestException("No content returned from URL");
            }
            String text = htmlToPlainText(body);
            if (text.length() < MIN_USEFUL_CHARS) {
                throw new BadRequestException(
                        "Could not extract enough job description text from this URL. "
                                + "Many sites (e.g. LinkedIn) require login — paste the description instead.");
            }
            return text;
        } catch (BadRequestException ex) {
            throw ex;
        } catch (RestClientResponseException ex) {
            throw new BadRequestException(
                    "Failed to fetch URL (" + ex.getStatusCode().value() + "). Paste the job description manually.");
        } catch (Exception ex) {
            throw new BadRequestException("Failed to fetch URL: " + ex.getMessage());
        }
    }

    public String displayNameForUrl(String url) {
        URI uri = URI.create(url.trim());
        String host = uri.getHost() != null ? uri.getHost() : "job-url";
        String path = uri.getPath();
        if (path != null && path.length() > 1) {
            String slug = path.replaceAll("/$", "");
            if (slug.length() > 48) {
                slug = slug.substring(0, 48) + "…";
            }
            return host + slug;
        }
        return host;
    }

    private URI validateUrl(String url) {
        URI uri;
        try {
            uri = URI.create(url);
        } catch (Exception ex) {
            throw new BadRequestException("Invalid URL");
        }
        if (uri.getScheme() == null || (!uri.getScheme().equalsIgnoreCase("http")
                && !uri.getScheme().equalsIgnoreCase("https"))) {
            throw new BadRequestException("Only http and https URLs are supported");
        }
        String host = uri.getHost();
        if (host == null || host.isBlank()) {
            throw new BadRequestException("Invalid URL host");
        }
        if (isBlockedHost(host)) {
            throw new BadRequestException("URL host is not allowed");
        }
        return uri;
    }

    private boolean isBlockedHost(String host) {
        String lower = host.toLowerCase();
        if (lower.equals("localhost") || lower.endsWith(".local")) {
            return true;
        }
        try {
            InetAddress address = InetAddress.getByName(host);
            if (address.isAnyLocalAddress()
                    || address.isLoopbackAddress()
                    || address.isLinkLocalAddress()
                    || address.isSiteLocalAddress()) {
                return true;
            }
        } catch (Exception ignored) {
            // allow DNS resolution failure to proceed; fetch will fail naturally
        }
        return false;
    }

    private String htmlToPlainText(String html) {
        String noScripts = TAGS.matcher(html).replaceAll(" ");
        String text = HTML_TAGS.matcher(noScripts).replaceAll(" ");
        return text.replaceAll("&nbsp;", " ")
                .replaceAll("&amp;", "&")
                .replaceAll("&lt;", "<")
                .replaceAll("&gt;", ">")
                .replaceAll("\\s+", " ")
                .trim();
    }
}
