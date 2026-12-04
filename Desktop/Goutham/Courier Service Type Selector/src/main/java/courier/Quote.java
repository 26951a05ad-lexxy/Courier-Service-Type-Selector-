package courier;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Locale;

/**
 * Immutable result of pricing one {@link Shipment}.
 *
 * <p>The quote stores a snapshot of every charge so the page can show the full
 * breakdown without recalculating anything.</p>
 */
public class Quote {

    private final String serviceName;
    private final String serviceCode;
    private final String weightText;
    private final BigDecimal weightKg;
    private final BigDecimal perKgRate;
    private final String zoneName;
    private final BigDecimal baseCharge;
    private final BigDecimal weightCharge;
    private final BigDecimal zoneFee;
    private final BigDecimal total;
    private final String deliveryEstimate;

    private Quote(Shipment shipment) {
        this.serviceName = shipment.getServiceName();
        this.serviceCode = shipment.getServiceCode();
        this.weightText = shipment.getDisplayWeight();
        this.weightKg = shipment.getWeightKg();
        this.perKgRate = shipment.getPerKgRate();
        this.zoneName = shipment.getZone().getDisplayName();
        this.baseCharge = shipment.getBaseCharge();
        this.weightCharge = shipment.calculateWeightCharge();
        this.zoneFee = shipment.getZoneFee();
        this.total = shipment.calculatePrice();
        this.deliveryEstimate = shipment.getDeliveryEstimate();
    }

    public static Quote from(Shipment shipment) {
        if (shipment == null) {
            throw new IllegalArgumentException("A shipment is required to build a quote.");
        }
        return new Quote(shipment);
    }

    public String getServiceName() {
        return serviceName;
    }

    public String getServiceCode() {
        return serviceCode;
    }

    public String getWeightText() {
        return weightText;
    }

    public BigDecimal getWeightKg() {
        return weightKg;
    }

    public BigDecimal getPerKgRate() {
        return perKgRate;
    }

    public String getZoneName() {
        return zoneName;
    }

    public BigDecimal getBaseCharge() {
        return baseCharge;
    }

    public BigDecimal getWeightCharge() {
        return weightCharge;
    }

    public BigDecimal getZoneFee() {
        return zoneFee;
    }

    public BigDecimal getTotal() {
        return total;
    }

    public String getDeliveryEstimate() {
        return deliveryEstimate;
    }

    /** Formats an amount like 172.5 as "\u20B9172.50". */
    public static String formatAmount(BigDecimal amount) {
        BigDecimal safe = amount == null ? BigDecimal.ZERO : amount;
        return "\u20B9" + String.format(Locale.US, "%,.2f", safe.setScale(2, RoundingMode.HALF_UP));
    }
}
