public class Main {
    public static void main(String[] args) {
        if (args.length < 1) {
            System.out.println("Usage: java Main <input_file>");
            return;
        }
        BookClubApp app = new BookClubApp();
        app.run(args[0]);
    }
}
