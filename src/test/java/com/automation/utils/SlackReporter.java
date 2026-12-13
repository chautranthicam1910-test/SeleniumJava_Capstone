package com.automation.utils;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class SlackReporter {
    private static final String BOT_TOKEN = System.getenv("SLACK_BOT_TOKEN");

    private static final String BUG_CHANNEL_ID = "C0CSTHLRFDE";
    private static final String REPORT_CHANNEL_ID = "C0CS2T85LH2";

    private static final String SLACK_BASE_API = "https://slack.com";
    private static final String SLACK_POST_URL = SLACK_BASE_API + "/api/chat.postMessage";
    private static final String SLACK_GET_UPLOAD_URL = SLACK_BASE_API + "/api/files.getUploadURLExternal";
    private static final String SLACK_COMPLETE_UPLOAD_URL = SLACK_BASE_API + "/api/files.completeUploadExternal";

    private static final HttpClient CLIENT = HttpClient.newHttpClient();

    public static String createBugTicket(String bugId, String testName, String description, String errorMsg, String stackTrace, byte[] screenshotBytes) {
        byte[] allureImg = getLatestAllureScreenshot();
        if (allureImg != null && allureImg.length > 0) {
            screenshotBytes = allureImg;
        }

        String title = (description != null && !description.isBlank()) ? description : testName;
        String payload = """
            {
              "channel": "%s",
              "text": "🐞 [%s] Auto Bug: %s",
              "blocks": [
                {
                  "type": "header",
                  "text": { "type": "plain_text", "text": "🐞 %s | %s" }
                },
                {
                  "type": "section",
                  "fields": [
                    { "type": "mrkdwn", "text": "*Test Method:*\\n`%s`" },
                    { "type": "mrkdwn", "text": "*Status:*\\n🔴 OPEN" }
                  ]
                },
                {
                  "type": "section",
                  "text": { "type": "mrkdwn", "text": "*Bug:*\\n```%s```" }
                }
              ]
            }
            """.formatted(
                BUG_CHANNEL_ID,
                bugId, escapeJson(title),
                bugId, escapeJson(title),
                escapeJson(testName),
                escapeJson(truncate(errorMsg, 500))
        );

        String responseBody = postJsonToSlack(SLACK_POST_URL, payload);
        String threadTs = extractJsonValue(responseBody, "ts");

        if (threadTs != null) {
            replyInThread(BUG_CHANNEL_ID, threadTs, "*Stack Trace:*\n```" + truncate(stackTrace, 2500) + "```");
            if (screenshotBytes != null && screenshotBytes.length > 0) {
                uploadScreenshotToThread(BUG_CHANNEL_ID, threadTs, bugId + ".png", screenshotBytes);
            }
            return "https://slack.com" + "/archives/" + BUG_CHANNEL_ID + "/p" + threadTs.replace(".", "");
        }
        return "Created #bugs";
    }

    public static void sendSummaryReport(int passed, int failed, int skipped, long durationSec, String bugLinksSummary) {
        int total = passed + failed + skipped;
        double passRate = total > 0 ? (passed * 100.0 / total) : 0;
        String statusIcon = failed > 0 ? "⚠️" : "✅";

        String payload = """
            {
              "channel": "%s",
              "text": "%s Automation Test Report : %d/%d Passed",
              "blocks": [
                {
                  "type": "header",
                  "text": { "type": "plain_text", "text": "%sAUTOMATION TEST RESULT" }
                },
                {
                  "type": "section",
                  "fields": [
                    { "type": "mrkdwn", "text": "*Total Cases:* %d" },
                    { "type": "mrkdwn", "text": "*Pass Rate:* %.1f%%" },
                    { "type": "mrkdwn", "text": "*Passed:* %d" },
                    { "type": "mrkdwn", "text": "*Failed:* %d | * Skipped:* %d" },
                    { "type": "mrkdwn", "text": "*Duration:* %ds" },
                    { "type": "mrkdwn", "text": "*Allure Report:* `build/reports/allure-report/index.html`" }
                  ]
                },
                {
                  "type": "section",
                  "text": { "type": "mrkdwn", "text": "*Bug list:*\\n%s" }
                }
              ]
            }
            """.formatted(
                REPORT_CHANNEL_ID,
                statusIcon, passed, total,
                statusIcon,
                total, passRate, passed, failed, skipped, durationSec,
                escapeJson(bugLinksSummary.isEmpty() ? "_No bugs found._" : bugLinksSummary)
        );

        postJsonToSlack(SLACK_POST_URL, payload);
    }

    private static void uploadScreenshotToThread(String channelId, String threadTs, String fileName, byte[] imageBytes) {
        if (BOT_TOKEN == null || BOT_TOKEN.isBlank()) return;
        try {
            // Step 1: Get upload URL from Slack
            String getUrlApi = SLACK_GET_UPLOAD_URL + "?filename=" + fileName + "&length=" + imageBytes.length;
            HttpRequest urlReq = HttpRequest.newBuilder()
                    .uri(URI.create(getUrlApi))
                    .header("Authorization", "Bearer " + BOT_TOKEN)
                    .GET()
                    .build();
            String urlRes = CLIENT.send(urlReq, HttpResponse.BodyHandlers.ofString()).body();
            String uploadUrl = extractJsonValue(urlRes, "upload_url");
            String fileId = extractJsonValue(urlRes, "file_id");
            if (uploadUrl == null || fileId == null) {
                System.err.println("[Slack Upload Step 1 Error] " + urlRes);
                return;
            }

            uploadUrl = uploadUrl.replace("\\/", "/");

            // Step 2: Upload the binary image to upload_url
            HttpRequest uploadReq = HttpRequest.newBuilder()
                    .uri(URI.create(uploadUrl))
                    .header("Content-Type", "application/octet-stream")
                    .POST(HttpRequest.BodyPublishers.ofByteArray(imageBytes))
                    .build();
            CLIENT.send(uploadReq, HttpResponse.BodyHandlers.ofString());

            // Step 3: Complete and attach the image to the correct Bug Thread
            String completePayload = """
                {
                  "files": [{ "id": "%s", "title": "%s" }],
                  "channel_id": "%s",
                  "thread_ts": "%s",
                  "initial_comment": "Screen capture:"
                }
                """.formatted(fileId, escapeJson(fileName), channelId, threadTs);
            postJsonToSlack(SLACK_COMPLETE_UPLOAD_URL, completePayload);
        } catch (Exception e) {
            System.err.println("[Slack Upload Image Error] " + e.getMessage());
        }
    }

    private static void replyInThread(String channel, String threadTs, String text) {
        String payload = """
            { "channel": "%s", "thread_ts": "%s", "text": "%s" }
            """.formatted(channel, threadTs, escapeJson(text));
        postJsonToSlack(SLACK_POST_URL, payload);
    }

    private static String postJsonToSlack(String url, String jsonPayload) {
        if (BOT_TOKEN == null || BOT_TOKEN.isBlank()) {
            System.err.println("[SlackReporter] MISSING SLACK_BOT_TOKEN!");
            return "";
        }
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .header("Content-Type", "application/json; charset=UTF-8")
                    .header("Authorization", "Bearer " + BOT_TOKEN)
                    .POST(HttpRequest.BodyPublishers.ofString(jsonPayload, StandardCharsets.UTF_8))
                    .build();
            HttpResponse<String> response = CLIENT.send(request, HttpResponse.BodyHandlers.ofString());
            if (!response.body().contains("\"ok\":true")) {
                System.err.println("[Slack API Error] " + response.body());
            }
            return response.body();
        } catch (Exception e) {
            e.printStackTrace();
            return "";
        }
    }

    private static String extractJsonValue(String json, String key) {
        Matcher m = Pattern.compile("\"" + key + "\":\"([^\"]+)\"").matcher(json);
        return m.find() ? m.group(1) : null;
    }

    private static String escapeJson(String text) {
        if (text == null) return "";
        return text.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\r", "")
                .replace("\n", "\\n")
                .replace("\t", "\\t");
    }

    private static String truncate(String text, int maxLength) {
        if (text == null) return "";
        return text.length() <= maxLength ? text : text.substring(0, maxLength) + "...";
    }

    private static byte[] getLatestAllureScreenshot() {
        try {
            java.nio.file.Path allureDir = java.nio.file.Paths.get("build/allure-results");
            if (!java.nio.file.Files.exists(allureDir)) return null;

            return java.nio.file.Files.list(allureDir)
                    .filter(p -> p.toString().endsWith("-attachment.png"))
                    .max(java.util.Comparator.comparingLong(p -> p.toFile().lastModified()))
                    .map(p -> {
                        try {
                            return java.nio.file.Files.readAllBytes(p);
                        } catch (Exception e) {
                            return null;
                        }
                    })
                    .orElse(null);
        } catch (Exception e) {
            return null;
        }
    }
}
