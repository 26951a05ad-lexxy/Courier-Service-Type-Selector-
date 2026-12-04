package courier;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Fills the HTML templates with Java-generated content.
 *
 * <p>Placeholders such as <code>{{RESULT_PANEL}}</code> are replaced with markup
 * that this class builds from real objects, so the quote result, the service
 * dropdown and the error messages always come from Java.</p>
 */
public final class PageRenderer {

    private PageRenderer() {
    }

    /** Renders the quote page, including the dropdowns, errors and result. */
    public static String quotePage(String template, QuoteRequest request, Quote quote) {
        Map<String, String> tokens = new LinkedHashMap<>();
        tokens.put("SERVICE_OPTIONS", buildServiceOptions(request.getSelectedServiceCode()));
        tokens.put("ZONE_OPTIONS", buildZoneOptions(request.getZone()));
        tokens.put("WEIGHT_VALUE", escape(request.getRawWeight()));
        tokens.put("ERROR_SUMMARY", buildErrorSummary(request.getErrors()));
        tokens.put("RESULT_PANEL", quote == null ? buildEmptyResult() : buildResultPanel(quote));
        return fill(template, tokens);
    }

    private static String buildServiceOptions(String selectedCode) {
        StringBuilder html = new StringBuilder();
        for (Shipment shipment : ServiceCatalog.getAvailableShipments()) {
            boolean selected = shipment.getServiceCode().equalsIgnoreCase(selectedCode);
            html.append("          <option value=\"").append(shipment.getServiceCode()).append("\"")
                    .append(selected ? " selected" : "")
                    .append(">")
                    .append(escape(shipment.getServiceName()))
                    .append(" - ").append(escape(shipment.getDeliveryEstimate()))
                    .append("</option>\n");
        }
        return html.toString();
    }

    private static String buildZoneOptions(Zone selectedZone) {
        StringBuilder html = new StringBuilder();
        for (Zone zone : Zone.values()) {
            boolean selected = selectedZone == zone;
            html.append("          <option value=\"").append(zone.getCode()).append("\"")
                    .append(selected ? " selected" : "")
                    .append(">")
                    .append(escape(zone.getDisplayName()))
                    .append("</option>\n");
        }
        return html.toString();
    }

    private static String buildErrorSummary(List<String> errors) {
        if (errors.isEmpty()) {
            return "";
        }
        StringBuilder html = new StringBuilder();
        html.append("<div class=\"alert alert-error\" role=\"alert\">\n");
        html.append("            <span class=\"alert-icon\" aria-hidden=\"true\">!</span>\n");
        html.append("            <div class=\"alert-body\">\n");
        html.append("              <strong>We could not calculate that quote</strong>\n");
        html.append("              <ul>\n");
        for (String error : errors) {
            html.append("                <li>").append(escape(error)).append("</li>\n");
        }
        html.append("              </ul>\n");
        html.append("            </div>\n");
        html.append("          </div>");
        return html.toString();
    }

    private static String buildEmptyResult() {
        return """
                <aside class="result-panel result-panel--empty" aria-labelledby="result-title">
                  <span class="badge">Awaiting details</span>
                  <h2 id="result-title">Your quote appears here</h2>
                  <p class="result-intro">Choose a service, enter the parcel weight and pick a destination
                    zone. Java will calculate the full breakdown and delivery window instantly.</p>
                  <ul class="result-checklist">
                    <li>Base charge</li>
                    <li>Weight charge</li>
                    <li>Zone fee</li>
                    <li>Total and delivery estimate</li>
                  </ul>
                </aside>""";
    }

    private static String buildResultPanel(Quote quote) {
        StringBuilder html = new StringBuilder();
        html.append("<aside class=\"result-panel result-panel--ready\" aria-labelledby=\"result-title\">\n");
        html.append("            <div class=\"result-top\">\n");
        html.append("              <span class=\"badge badge-accent\">Quote ready</span>\n");
        html.append("              <h2 id=\"result-title\">").append(escape(quote.getServiceName()))
                .append(" delivery</h2>\n");
        html.append("              <p class=\"result-meta\">").append(escape(quote.getWeightText()))
                .append(" kg parcel &middot; ").append(escape(quote.getZoneName())).append("</p>\n");
        html.append("            </div>\n");

        html.append("            <div class=\"result-total\" aria-label=\"Total amount\">\n");
        html.append("              <span class=\"total-label\">Total amount</span>\n");
        html.append("              <strong class=\"total-value\">")
                .append(escape(Quote.formatAmount(quote.getTotal()))).append("</strong>\n");
        html.append("              <span class=\"total-note\">All charges included &middot; fixed prototype rates</span>\n");
        html.append("            </div>\n");

        html.append("            <dl class=\"breakdown\">\n");
        appendBreakdownRow(html, "Courier service", quote.getServiceName());
        appendBreakdownRow(html, "Parcel weight", quote.getWeightText() + " kg");
        appendBreakdownRow(html, "Destination zone", quote.getZoneName());
        appendBreakdownRow(html, "Base charge", Quote.formatAmount(quote.getBaseCharge()));
        appendBreakdownRow(html, "Weight charge (" + quote.getWeightText() + " kg \u00D7 "
                + Quote.formatAmount(quote.getPerKgRate()) + ")", Quote.formatAmount(quote.getWeightCharge()));
        appendBreakdownRow(html, "Zone fee", Quote.formatAmount(quote.getZoneFee()));
        html.append("              <div class=\"breakdown-row breakdown-row--total\">\n");
        html.append("                <dt>Total</dt>\n");
        html.append("                <dd>").append(escape(Quote.formatAmount(quote.getTotal()))).append("</dd>\n");
        html.append("              </div>\n");
        html.append("            </dl>\n");

        html.append("            <div class=\"eta-card\">\n");
        html.append("              <span class=\"eta-label\">Estimated delivery</span>\n");
        html.append("              <strong class=\"eta-value\">").append(escape(quote.getDeliveryEstimate()))
                .append("</strong>\n");
        html.append("            </div>\n");
        html.append("            <a class=\"btn btn-secondary btn-block\" href=\"/quote\">Calculate another quote</a>\n");
        html.append("          </aside>");
        return html.toString();
    }

    private static void appendBreakdownRow(StringBuilder html, String label, String value) {
        html.append("              <div class=\"breakdown-row\">\n");
        html.append("                <dt>").append(escape(label)).append("</dt>\n");
        html.append("                <dd>").append(escape(value)).append("</dd>\n");
        html.append("              </div>\n");
    }

    /** Java-generated 404 page, kept visually consistent with the site. */
    public static String notFoundPage(String path) {
        return """
                <!DOCTYPE html>
                <html lang="en">
                <head>
                  <meta charset="UTF-8">
                  <meta name="viewport" content="width=device-width, initial-scale=1">
                  <title>Page not found - Parcelis</title>
                  <link rel="stylesheet" href="/style.css">
                </head>
                <body>
                  <main id="main" class="section">
                    <div class="container narrow">
                      <div class="card pad-lg center">
                        <span class="badge">404</span>
                        <h1 class="h2">This route is not on our delivery map</h1>
                        <p class="lead">""" + escape(path) + """
                          does not exist on this server. Head back to the home page or start a new quote.</p>
                        <div class="button-row center-row">
                          <a class="btn btn-primary" href="/">Back to home</a>
                          <a class="btn btn-secondary" href="/quote">Get a quote</a>
                        </div>
                      </div>
                    </div>
                  </main>
                </body>
                </html>""";
    }

    private static String fill(String template, Map<String, String> tokens) {
        String result = template;
        for (Map.Entry<String, String> entry : tokens.entrySet()) {
            result = result.replace("{{" + entry.getKey() + "}}", entry.getValue());
        }
        return result;
    }

    /** Escapes text before it is placed inside HTML. */
    public static String escape(String value) {
        if (value == null) {
            return "";
        }
        return value.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;");
    }
}
