package courier;

/**
 * Destination zones used to work out the zone fee of a shipment.
 */
public enum Zone {

    A("A", "Zone A", "Nearby"),
    B("B", "Zone B", "Regional"),
    C("C", "Zone C", "Remote");

    private final String code;
    private final String label;
    private final String area;

    Zone(String code, String label, String area) {
        this.code = code;
        this.label = label;
        this.area = area;
    }

    public String getCode() {
        return code;
    }

    public String getLabel() {
        return label;
    }

    public String getArea() {
        return area;
    }

    /** Example: "Zone B \u2014 Regional" */
    public String getDisplayName() {
        return label + " \u2014 " + area;
    }

    /**
     * Finds a zone by its code ("A") or label ("Zone A").
     *
     * @return the matching zone, or {@code null} when the value is unknown.
     */
    public static Zone fromCode(String value) {
        if (value == null) {
            return null;
        }
        String cleaned = value.trim();
        if (cleaned.isEmpty()) {
            return null;
        }
        for (Zone zone : values()) {
            if (zone.code.equalsIgnoreCase(cleaned) || zone.label.equalsIgnoreCase(cleaned)) {
                return zone;
            }
        }
        return null;
    }
}
