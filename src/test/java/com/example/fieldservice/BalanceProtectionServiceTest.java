package com.example.fieldservice;

public final class BalanceProtectionServiceTest {
    public static void main(String[] args) throws Exception {
        RecordingClient client = new RecordingClient();
        BalanceProtectionService service = new BalanceProtectionService(client, 5.00, 25.00, "ops@example.com");
        if (!service.protectIfNeeded(4.00) || client.configureCalls != 1 || client.emailCalls != 1) {
            throw new AssertionError("low balance must configure recharge and notify operations");
        }
        if (service.protectIfNeeded(8.00)) {
            throw new AssertionError("healthy balance must not configure recharge");
        }
        System.out.println("BalanceProtectionServiceTest passed");
    }

    private static final class RecordingClient extends InfraiClient {
        int configureCalls;
        int emailCalls;

        RecordingClient() { super(System.getenv("INFRAI_API_KEY"), "https://example.invalid"); }

        @Override public String configureAutorecharge(double trigger, double amount) {
            configureCalls++;
            return "{\"ok\":true}";
        }

        @Override public String sendEmail(String to, String subject, String body) {
            emailCalls++;
            return "{\"ok\":true}";
        }
    }
}
