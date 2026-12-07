package pricing;

import java.math.BigDecimal;
import java.util.List;

public final class PriceList {
    private PriceList() {}

    public static List<String> carriers() {
        return List.of("DHL", "DPD", "FedEx", "UPS");
    }

    /** Price in euros, or null when the carrier has no price list. */
    public static BigDecimal quote(String carrier, double kg) throws PricingException {
        if (kg <= 0) throw new PricingException("weight must be positive: " + kg);
        BigDecimal base = switch (carrier) {
            case "DHL" -> new BigDecimal("4.90");
            case "UPS" -> new BigDecimal("5.50");
            case "FedEx" -> new BigDecimal("6.20");
            default -> null;
        };
        if (base == null) return null;
        return base.add(new BigDecimal("0.80").multiply(BigDecimal.valueOf(kg)));
    }
}
