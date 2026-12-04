package courier;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Abstract base class for every courier service.
 *
 * <p>A shipment knows the parcel weight and the destination zone, and every
 * concrete service supplies its own pricing rules and delivery estimate.</p>
 */
public abstract class Shipment {

    private final BigDecimal weightKg;
    private final Zone zone;

    protected Shipment(BigDecimal weightKg, Zone zone) {
        if (weightKg == null) {
            throw new IllegalArgumentException("Parcel weight is required.");
        }
        if (zone == null) {
            throw new IllegalArgumentException("Destination zone is required.");
        }
        this.weightKg = weightKg;
        this.zone = zone;
    }

    public BigDecimal getWeightKg() {
        return weightKg;
    }

    public Zone getZone() {
        return zone;
    }

    public abstract String getServiceCode();

    public abstract String getServiceName();

    public abstract String getDescription();

    /** Fixed handling charge for the service, in rupees. */
    public abstract BigDecimal getBaseCharge();

    /** Price charged for every kilogram of parcel weight, in rupees. */
    public abstract BigDecimal getPerKgRate();

    /** Fee that depends on the destination zone, in rupees. */
    public abstract BigDecimal getZoneFee();

    /** Human readable delivery window, for example "1-2 days". */
    public abstract String getDeliveryEstimate();

    /** Weight part of the price: parcel weight multiplied by the per-kg rate. */
    public BigDecimal calculateWeightCharge() {
        return weightKg.multiply(getPerKgRate()).setScale(2, RoundingMode.HALF_UP);
    }

    /** Full price of the shipment: base charge + weight charge + zone fee. */
    public abstract BigDecimal calculatePrice();

    /** Weight without trailing zeros, for example "1.5" instead of "1.50". */
    public String getDisplayWeight() {
        BigDecimal normalised = weightKg.stripTrailingZeros();
        if (normalised.scale() < 0) {
            normalised = normalised.setScale(0);
        }
        return normalised.toPlainString();
    }
}
