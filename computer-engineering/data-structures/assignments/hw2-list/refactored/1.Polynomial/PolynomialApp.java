import java.util.Scanner;

public class PolynomialApp {
    public void run() {
        try (Scanner sc = new Scanner(System.in)) {
            Polynomial firstPoly = readPolynomial(sc);
            Polynomial secondPoly = readPolynomial(sc);
            Polynomial productPoly = Polynomial.multiply(firstPoly, secondPoly);
            System.out.println("Res: " + productPoly);
        }
    }

    private Polynomial readPolynomial(Scanner sc) {
        Polynomial poly = new Polynomial();
        int exp;
        do {
            int coef = sc.nextInt();
            exp = sc.nextInt();
            poly.appendTerm(coef, exp);
        } while (exp != 0);
        return poly;
    }
}
