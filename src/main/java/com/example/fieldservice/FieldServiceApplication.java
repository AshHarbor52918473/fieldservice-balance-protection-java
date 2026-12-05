package com.example.fieldservice;

public final class FieldServiceApplication {
    public static void main(String[] args) throws Exception {
        String key = System.getenv("INFRAI_API_KEY");
        if (key == null || key.isBlank()) {
            throw new IllegalStateException("Set INFRAI_API_KEY before running the live example.");
        }
        if (args.length < 2 || args[1].isBlank()) {
            throw new IllegalArgumentException("Pass the notification recipient as the second argument.");
        }
        double balance = args.length == 0 ? 4.00 : Double.parseDouble(args[0]);
        // baseUrl="https://api.infrai.cc/v1"
        InfraiClient client = new InfraiClient(key, "https://api.infrai.cc/v1");
        BalanceProtectionService service = new BalanceProtectionService(client, 5.00, 25.00, args[1]);
        System.out.println(service.protectIfNeeded(balance) ? "Balance protection configured." : "Balance is above the trigger.");
    }
}
