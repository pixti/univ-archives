public class PolynomialPrinter {
    public static void print(Polynomial poly) {
        int count = poly.getTermCnt();

        if (count == 0) {
            System.out.println("0");
            return;
        }

        for (int i = 0; i < count; i++) {
            Term t = poly.getTerm(i);
            System.out.print((int)t.getCoef() + "x^" + t.getExp());

            if (i < count - 1) {
                System.out.print(" + ");
            }
        }
        System.out.println();
    }
}