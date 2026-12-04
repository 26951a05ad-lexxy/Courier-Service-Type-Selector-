package courier;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Express courier: prioritised 1-2 day delivery.
 */
public class ExpressShipment extends Shipment {

    private static final BigDecimal BASE_CHARGE = new BigDecimal("80.00");
    private static final BigDecimal PER_KG_RATE = new BigDecimal("35.00");

    private static final BigDecimal ZONE_A_FEE = new BigDecimal("20.00");
    private static final BigDecimal ZONE_B_FEE = new BigDecimal("40.00");
    private static final BigDecimal ZONE_C_FEE = new BigDecimal("70.00");

    public ExpressShipment(BigDecimal weightKg, Zone zone) {
        super(weightKg, zone);
    }

    @Override
    public String getServiceCode() {
        return "express";
    }

    @Override
    public String getServiceName() {
        return "Express";
    }

    @Override
    public String getDescription() {
        return "Faster, prioritised handling with a guaranteed 1-2 day delivery window.";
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
        return "1\u20132 days";
    }

    @Override
    public BigDecimal calculatePrice() {
        BigDecimal total = getBaseCharge()
                .add(calculateWeightCharge())
                .add(getZoneFee());
        return total.setScale(2, RoundingMode.HALF_UP);
    }
}
