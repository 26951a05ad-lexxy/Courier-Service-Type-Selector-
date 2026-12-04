package courier;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Same-Day courier: highest priority, delivered on the day of pickup.
 */
public class SameDayShipment extends Shipment {

    private static final BigDecimal BASE_CHARGE = new BigDecimal("140.00");
    private static final BigDecimal PER_KG_RATE = new BigDecimal("50.00");

    private static final BigDecimal ZONE_A_FEE = new BigDecimal("40.00");
    private static final BigDecimal ZONE_B_FEE = new BigDecimal("70.00");
    private static final BigDecimal ZONE_C_FEE = new BigDecimal("100.00");

    public SameDayShipment(BigDecimal weightKg, Zone zone) {
        super(weightKg, zone);
    }

    @Override
    public String getServiceCode() {
        return "same-day";
    }

    @Override
    public String getServiceName() {
        return "Same-Day";
    }

    @Override
    public String getDescription() {
        return "Priority pickup and same-day delivery for time-critical parcels.";
    }

    @Override
    public BigDecimal getBaseCharge() {
        return BASE_CHARGE;
    }

    @Override
    public BigDecimal getPerKgRate() {
        return PER_KG_RATE;
    }

    @Override
    public BigDecimal getZoneFee() {
        switch (getZone()) {
            case A:
                return ZONE_A_FEE;
            case B:
                return ZONE_B_FEE;
            default:
                return ZONE_C_FEE;
        }
    }

    @Override
    public String getDeliveryEstimate() {
        return "Same day";
    }

    @Override
    public BigDecimal calculatePrice() {
        BigDecimal total = getBaseCharge()
                .add(calculateWeightCharge())
                .add(getZoneFee());
        return total.setScale(2, RoundingMode.HALF_UP);
    }
}
