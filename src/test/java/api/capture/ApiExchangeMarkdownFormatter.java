package api.capture;

import java.util.List;
import java.util.Map;

public final class ApiExchangeMarkdownFormatter {

    private ApiExchangeMarkdownFormatter() {
    }

    public static String format(String testMethod, List<ApiExchange> exchanges) {
        StringBuilder markdown = new StringBuilder();

        markdown.append("# API Failure Details").append(System.lineSeparator());
        markdown.append(System.lineSeparator());

        markdown.append("## Test Method").append(System.lineSeparator());
        markdown.append(System.lineSeparator());
        markdown.append("`").append(nullSafe(testMethod)).append("`").append(System.lineSeparator());
        markdown.append(System.lineSeparator());

        markdown.append("## API Exchanges").append(System.lineSeparator());
        markdown.append(System.lineSeparator());

        if (exchanges == null || exchanges.isEmpty()) {
            markdown.append("No API exchanges were captured for this test.")
                    .append(System.lineSeparator());
            return markdown.toString();
        }

        for (int index = 0; index < exchanges.size(); index++) {
            ApiExchange exchange = exchanges.get(index);

            markdown.append("### Exchange ").append(index + 1).append(System.lineSeparator());
            markdown.append(System.lineSeparator());

            markdown.append("```text").append(System.lineSeparator());
            markdown.append(nullSafe(exchange.getHttpMethod()))
                    .append(" ")
                    .append(nullSafe(exchange.getUri()))
                    .append(System.lineSeparator());
            markdown.append("Status: ")
                    .append(exchange.getStatusCode())
                    .append(System.lineSeparator());
            markdown.append("Duration: ")
                    .append(exchange.getDurationMs())
                    .append(" ms")
                    .append(System.lineSeparator());
            markdown.append("```").append(System.lineSeparator());
            markdown.append(System.lineSeparator());

            appendHeaders(markdown, "Request Headers", exchange.getRequestHeaders());
            appendHeaders(markdown, "Response Headers", exchange.getResponseHeaders());

            markdown.append("#### Request Body").append(System.lineSeparator());
            markdown.append(System.lineSeparator());
            markdown.append("```json").append(System.lineSeparator());
            markdown.append(nullSafe(exchange.getRequestBody())).append(System.lineSeparator());
            markdown.append("```").append(System.lineSeparator());
            markdown.append(System.lineSeparator());

            markdown.append("#### Response Body").append(System.lineSeparator());
            markdown.append(System.lineSeparator());
            markdown.append("```json").append(System.lineSeparator());
            markdown.append(nullSafe(exchange.getResponseBody())).append(System.lineSeparator());
            markdown.append("```").append(System.lineSeparator());
            markdown.append(System.lineSeparator());
        }

        return markdown.toString();
    }

    private static void appendHeaders(StringBuilder markdown,
                                      String title,
                                      Map<String, String> headers) {
        markdown.append("#### ").append(title).append(System.lineSeparator());
        markdown.append(System.lineSeparator());

        if (headers == null || headers.isEmpty()) {
            markdown.append("No headers captured.").append(System.lineSeparator());
            markdown.append(System.lineSeparator());
            return;
        }

        markdown.append("| Header | Value |").append(System.lineSeparator());
        markdown.append("|---|---|").append(System.lineSeparator());

        for (Map.Entry<String, String> header : headers.entrySet()) {
            markdown.append("| `")
                    .append(escapeMarkdownTableCell(header.getKey()))
                    .append("` | `")
                    .append(escapeMarkdownTableCell(header.getValue()))
                    .append("` |")
                    .append(System.lineSeparator());
        }

        markdown.append(System.lineSeparator());
    }

    private static String escapeMarkdownTableCell(String value) {
        return nullSafe(value)
                .replace("|", "\\|")
                .replace("\r", " ")
                .replace("\n", " ");
    }

    private static String nullSafe(String value) {
        return value == null ? "" : value;
    }
}

