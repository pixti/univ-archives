public class Term {
    private final int coef;
    private final int exp;

    public Term(int coef, int exp) {
        this.coef = coef;
        this.exp = exp;
    }

    public int getCoef() {
        return coef;
    }

    public int getExp() {
        return exp;
    }

    public int compareExp(Term other) {
        return Integer.compare(this.exp, other.exp);
    }

    public String formatUnsigned() {
        int absCoef = Math.abs(coef);
        if (exp == 0) {
            return String.valueOf(absCoef);
        }
        String coefPart = (absCoef == 1) ? "" : String.valueOf(absCoef);
        if (exp == 1) {
            return coefPart + "x";
        }
        return coefPart + "x^" + exp;
    }
}
