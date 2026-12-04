package courier;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/**
 * Validated form input for the quote calculator.
 *
 * <p>Every value that arrives from the browser is checked again in Java. When
 * anything is wrong the request keeps the error messages and no quote is
 * produced.</p>
 */
public final class QuoteRequest {

    private final Shipment shipment;
    private final Zone zone;
    private final String rawWeight;
    private final String rawService;
    private final List<String> errors;

    private QuoteRequest(Shipment shipment, Zone zone, String rawWeight, String rawService, List<String> errors) {
        this.shipment = shipment;
        this.zone = zone;
        this.rawWeight = rawWeight;
        this.rawService = rawService;
        this.errors = Collections.unmodifiableList(new ArrayList<>(errors));
    }

    /** A request with no values yet, used when the page is first opened. */
    public static QuoteRequest empty(String preselectedService) {
        return new QuoteRequest(null, null, "", preselectedService, Collections.emptyList());
    }

    /**
     * Validates the submitted service, weight and zone.
     *
     * @return a request that either contains a ready {@link Shipment} or a list
     *         of human readable errors.
     */
    public static QuoteRequest validate(String service, String weight, String zone) {
        List<String> errors = new ArrayList<>();
        String serviceText = service == null ? "" : service.trim();
        String weightText = weight == null ? "" : weight.trim();

        if (serviceText.isEmpty()) {
            errors.add("Please choose a courier service.");
        } else if (!ServiceCatalog.isKnownService(serviceText)) {
            errors.add("That courier service is not available. Choose Standard, Express or Same-Day.");
        }

        BigDecimal weightValue = null;
        if (weightText.isEmpty()) {
            errors.add("Please enter the parcel weight in kilograms.");
        } else {
            try {
                weightValue = new BigDecimal(weightText);
                if (weightValue.signum() < 0) {
                    errors.add("Parcel weight cannot be negative.");
                    weightValue = null;
                } else if (weightValue.compareTo(BigDecimal.ZERO) == 0) {
                    errors.add("Parcel weight must be greater than zero.");
                    weightValue = null;
                }
            } catch (NumberFormatException exception) {
                errors.add("Parcel weight must be a number, for example 1.5.");
                weightValue = null;
            }
        }

        Zone parsedZone = Zone.fromCode(zone);
        if (zone == null || zone.trim().isEmpty()) {
            errors.add("Please choose a destination zone.");
        } else if (parsedZone == null) {
            errors.add("That destination zone is not available. Choose Zone A, Zone B or Zone C.");
        }

        if (!errors.isEmpty()) {
            return new QuoteRequest(null, parsedZone, weightText, serviceText, errors);
        }

        Shipment shipment = ServiceCatalog.createShipment(serviceText, weightValue, parsedZone);
        if (shipment == null) {
            errors.add("We could not build a shipment for that selection. Please try again.");
            return new QuoteRequest(null, parsedZone, weightText, serviceText, errors);
        }
        return new QuoteRequest(shipment, parsedZone, weightText, serviceText, errors);
    }

    public boolean hasErrors() {
        return !errors.isEmpty();
    }

    public List<String> getErrors() {
        return errors;
    }

    public Shipment getShipment() {
        return shipment;
    }

    public Zone getZone() {
        return zone;
    }

    public String getRawWeight() {
        return rawWeight;
    }

    /** Lower-cased service code, used to keep the dropdown selection. */
    public String getSelectedServiceCode() {
        return rawService == null ? "" : rawService.trim().toLowerCase(Locale.ROOT);
    }
}
