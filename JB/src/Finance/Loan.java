package Finance;

import java.io.Serializable;

public class Loan implements Serializable {
    private double principal;
    private double apr;
    private int months;
    private double monthlyFee;

    public Loan(double principal, double apr, int months) {
        this.principal = principal;
        this.apr = apr;
        this.months = months;
        this.monthlyFee = calculatePayment();
    }

    private double calculatePayment() {
        double monthlyRate = (apr / 100) / 12;
        return (principal * monthlyRate) / (1 - Math.pow(1 + monthlyRate, -months));
    }

    public double getTotalToPay() { return monthlyFee * months; }
    public double getMonthlyFee() { return monthlyFee; }

    @Override
    public String toString() {
        return String.format("Préstamo de %.2f€ al %.1f%% TAE | Cuota: %.2f€/mes",
                principal, apr, monthlyFee);
    }
}