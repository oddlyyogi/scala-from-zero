package pricing;

import shiplog.ShipLogApi;

public class JavaReport {
    public static void main(String[] args) {
        int delivered = ShipLogApi.delivered("data/shipments.csv");
        System.out.println("delivered: " + delivered);
        System.out.println("total: " + ShipLogApi.total(1.5, 2.5, 3.0));
        System.out.println("carriers: " + ShipLogApi.carriers());
    }
}
