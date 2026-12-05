package com.example.fieldservice;

public final class BalanceProtectionService {
    private final InfraiClient infrai;
    private final double triggerBalance;
    private final double rechargeAmount;
    private final String operationsEmail;

    public BalanceProtectionService(InfraiClient infrai, double triggerBalance, double rechargeAmount, String operationsEmail) {
        this.infrai = infrai;
        this.triggerBalance = triggerBalance;
        this.rechargeAmount = rechargeAmount;
        this.operationsEmail = operationsEmail;
    }

    public boolean protectIfNeeded(double balance) throws InfraiException {
        if (balance >= triggerBalance) {
            return false;
        }
        infrai.configureAutorecharge(triggerBalance, rechargeAmount);
        infrai.sendEmail(operationsEmail, "Field dispatch balance protected",
                "Automatic recharge is configured for the field-service account.");
        return true;
    }
}
