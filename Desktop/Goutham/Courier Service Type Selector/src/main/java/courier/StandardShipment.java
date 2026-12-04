package courier;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Standard courier: affordable 3-5 day delivery.
 */
public class StandardShipment extends Shipment {

    private static final BigDecimal BASE_CHARGE = new BigDecimal("40.00");
    private static final BigDecimal PER_KG_RATE = new BigDecimal("20.00");

    private static final BigDecimal ZONE_A_FEE = new BigDecimal("0.00");
    private static final BigDecimal ZONE_B_FEE = new BigDecimal("20.00");
    private static final BigDecimal ZONE_C_FEE = new BigDecimal("40.00");

    public StandardShipment(BigDecimal weightKg, Zone zone) {
        super(weightKg, zone);
    }

    @Override
    public String getServiceCode() {
        return "standard";
    }

    @Override
    public String getServiceName() {
        return "Standard";
    }

    @Override
    public String getDescription() {
        return "Affordable, dependable delivery for parcels that are not in a hurry.";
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
        return "3\u20135 days";
    }

    @Override
    public BigDecimal calculatePrice() {
        BigDecimal total = getBaseCharge()
                .add(calculateWeightCharge())
                .add(getZoneFee());
        return total.setScale(2, RoundingMode.HALF_UP);
    }
}
