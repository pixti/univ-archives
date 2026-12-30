public class Polynomial {
    private static final int INITIAL_CAPACITY = 4;
    private static final int GROWTH_FACTOR = 2;

    private Term[] terms;
    private int termCount;

    public Polynomial() {
        this.terms = new Term[INITIAL_CAPACITY];
        this.termCount = 0;
    }

    public int getTermCount() {
        return termCount;
    }

    public boolean isZero() {
        return termCount == 0;
    }

    public Term getTerm(int index) {
        if (index < 0 || index >= termCount) {
            throw new IndexOutOfBoundsException("Invalid term index: " + index);
        }
        return terms[index];
    }

    public void appendTerm(int coef, int exp) {
        if (coef == 0) {
            return;
        }
        if (termCount == terms.length) {
            resize();
        }
        terms[termCount++] = new Term(coef, exp);
    }

    private void resize() {
        Term[] expandedTerms = new Term[terms.length * GROWTH_FACTOR];
        for (int index = 0; index < termCount; index++) {
            expandedTerms[index] = terms[index];
        }
        terms = expandedTerms;
    }

    public static Polynomial add(Polynomial firstPoly, Polynomial secondPoly) {
        Polynomial sumPoly = new Polynomial();
        int firstIdx = 0;
        int secondIdx = 0;

        while (firstIdx < firstPoly.termCount && secondIdx < secondPoly.termCount) {
            Term firstTerm = firstPoly.terms[firstIdx];
            Term secondTerm = secondPoly.terms[secondIdx];
            int cmp = firstTerm.compareExp(secondTerm);

            if (cmp > 0) {
                sumPoly.appendTerm(firstTerm.getCoef(), firstTerm.getExp());
                firstIdx++;
            } else if (cmp < 0) {
                sumPoly.appendTerm(secondTerm.getCoef(), secondTerm.getExp());
                secondIdx++;
            } else {
                int mergedCoef = firstTerm.getCoef() + secondTerm.getCoef();
                sumPoly.appendTerm(mergedCoef, firstTerm.getExp());
                firstIdx++;
                secondIdx++;
            }
        }

        appendRemaining(sumPoly, firstPoly, firstIdx);
        appendRemaining(sumPoly, secondPoly, secondIdx);
        return sumPoly;
    }

    private static void appendRemaining(Polynomial dest, Polynomial src, int startIdx) {
        for (int idx = startIdx; idx < src.termCount; idx++) {
            Term term = src.terms[idx];
            dest.appendTerm(term.getCoef(), term.getExp());
        }
    }

    public static Polynomial multiply(Polynomial firstPoly, Polynomial secondPoly) {
        Polynomial productPoly = new Polynomial();
        if (firstPoly.isZero() || secondPoly.isZero()) {
            return productPoly;
        }

        for (int idx = 0; idx < firstPoly.termCount; idx++) {
            Polynomial partialProduct = secondPoly.multiplyByTerm(firstPoly.terms[idx]);
            productPoly = Polynomial.add(productPoly, partialProduct);
        }
        return productPoly;
    }

    private Polynomial multiplyByTerm(Term factor) {
        Polynomial partialPoly = new Polynomial();
        for (int idx = 0; idx < termCount; idx++) {
            Term currentTerm = terms[idx];
            int newCoef = factor.getCoef() * currentTerm.getCoef();
            int newExp = factor.getExp() + currentTerm.getExp();
            partialPoly.appendTerm(newCoef, newExp);
        }
        return partialPoly;
    }

    @Override
    public String toString() {
        if (isZero()) {
            return "0";
        }
        StringBuilder sb = new StringBuilder();
        Term firstTerm = terms[0];
        if (firstTerm.getCoef() < 0) {
            sb.append("-");
        }
        sb.append(firstTerm.formatUnsigned());

        for (int idx = 1; idx < termCount; idx++) {
            Term currentTerm = terms[idx];
            sb.append(currentTerm.getCoef() < 0 ? " - " : " + ");
            sb.append(currentTerm.formatUnsigned());
        }
        return sb.toString();
    }
}
