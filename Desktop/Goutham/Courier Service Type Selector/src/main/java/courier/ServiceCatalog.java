package courier;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Central place that knows which courier services exist.
 *
 * <p>The catalog keeps an {@code ArrayList<Shipment>} of sample shipments so the
 * dropdown on the quote page is generated from real objects instead of being
 * hard-coded in the HTML.</p>
 */
public final class ServiceCatalog {

    private static final BigDecimal SAMPLE_WEIGHT = new BigDecimal("1.00");
    private static final ArrayList<Shipment> AVAILABLE_SHIPMENTS = new ArrayList<>();

    static {
        AVAILABLE_SHIPMENTS.add(new StandardShipment(SAMPLE_WEIGHT, Zone.A));
        AVAILABLE_SHIPMENTS.add(new ExpressShipment(SAMPLE_WEIGHT, Zone.A));
        AVAILABLE_SHIPMENTS.add(new SameDayShipment(SAMPLE_WEIGHT, Zone.A));
    }

    private ServiceCatalog() {
    }

    /** A fresh copy of the available services, in display order. */
    public static List<Shipment> getAvailableShipments() {
        return new ArrayList<>(AVAILABLE_SHIPMENTS);
    }

    public static boolean isKnownService(String code) {
        return findPrototype(code) != null;
    }

    /**
     * Builds the concrete shipment for a service code and parcel details.
     *
     * @return the shipment, or {@code null} when the service code is unknown.
     */
    public static Shipment createShipment(String code, BigDecimal weightKg, Zone zone) {
        if (code == null || weightKg == null || zone == null) {
            return null;
        }
        switch (code.trim().toLowerCase(Locale.ROOT)) {
            case "standard":
                return new StandardShipment(weightKg, zone);
            case "express":
                return new ExpressShipment(weightKg, zone);
            case "same-day":
                return new SameDayShipment(weightKg, zone);
            default:
                return null;
        }
    }

    private static Shipment findPrototype(String code) {
        if (code == null) {
            return null;
        }
        String cleaned = code.trim();
        for (Shipment shipment : AVAILABLE_SHIPMENTS) {
            if (shipment.getServiceCode().equalsIgnoreCase(cleaned)) {
                return shipment;
            }
        }
        return null;
    }
}
