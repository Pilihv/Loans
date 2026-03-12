package Finance;

import java.io.Serializable;
import java.time.LocalDate;

public class Investment implements Serializable {
    private static final long serialVersionUID = 1L;

    public enum Type {
        FIXED_TERM("Plazo Fijo", 0.04),
        INDEX_FUND("Fondo Indexado", 0.07),
        STOCKS("Acciones", 0.12);

        public final String name;
        public final double rate;
        Type(String name, double rate) { this.name = name; this.rate = rate; }
    }

    private Type type;
    private double investedAmount;
    private int years;
    private LocalDate startDate;

    public Investment(Type type, double investedAmount, int years) {
        this.type = type;
        this.investedAmount = investedAmount;
        this.years = years;
        this.startDate = LocalDate.now();
    }

    public double calculateFutureValue() {
        return investedAmount * Math.pow(1 + type.rate, years);
    }

    @Override
    public String toString() {
        return String.format("[%s] Invertido: %.2f€ | Fecha: %s | Proyección a %d años: %.2f€",
                type.name, investedAmount, startDate, years, calculateFutureValue());
    }
}
