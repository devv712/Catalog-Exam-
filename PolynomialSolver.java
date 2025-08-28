import java.io.*;
import java.util.*;
import org.json.JSONObject;

public class PolynomialSolver {

    public static void main(String[] args) throws Exception {
        // ---- Step 1: Read JSON from file ----
        String jsonData = new String(java.nio.file.Files.readAllBytes(
                java.nio.file.Paths.get("input.json")));
        JSONObject obj = new JSONObject(jsonData);

        JSONObject keys = obj.getJSONObject("keys");
        int n = keys.getInt("n");
        int k = keys.getInt("k");

        // ---- Step 2: Extract (x, y) pairs ----
        List<int[]> points = new ArrayList<>();
        for (String key : obj.keySet()) {
            if (key.equals("keys")) continue;

            int x = Integer.parseInt(key);
            JSONObject root = obj.getJSONObject(key);
            int base = Integer.parseInt(root.getString("base"));
            String value = root.getString("value");

            // decode value using base
            int y = Integer.parseInt(value, base);

            points.add(new int[]{x, y});
        }

        // ---- Step 3: Use first k points (here 3 for quadratic) ----
        int[][] selected = new int[k][2];
        for (int i = 0; i < k; i++) {
            selected[i][0] = points.get(i)[0]; // x
            selected[i][1] = points.get(i)[1]; // y
        }

        // ---- Step 4: Solve using Lagrange Interpolation ----
        double[] coeffs = lagrangeInterpolation(selected);

        // ---- Step 5: Print coefficients ----
        System.out.println("a = " + coeffs[0]);
        System.out.println("b = " + coeffs[1]);
        System.out.println("c = " + coeffs[2]);
    }

    // Function to compute polynomial coefficients via Lagrange
    private static double[] lagrangeInterpolation(int[][] pts) {
        double a = 0, b = 0, c = 0;

        for (int i = 0; i < pts.length; i++) {
            int xi = pts[i][0];
            int yi = pts[i][1];

            // basis polynomial
            double denom = 1;
            for (int j = 0; j < pts.length; j++) {
                if (i != j) denom *= (xi - pts[j][0]);
            }

            // polynomial factor (expand manually for quadratic)
            double A = 0, B = 0, C = 0;
            if (pts.length == 3) {
                int j = (i + 1) % 3;
                int k = (i + 2) % 3;

                int xj = pts[j][0];
                int xk = pts[k][0];

                // Expand (x - xj)(x - xk) = x^2 - (xj+xk)x + xj*xk
                A = 1.0;
                B = -(xj + xk);
                C = (xj * xk);
            }

            a += yi * (A / denom);
            b += yi * (B / denom);
            c += yi * (C / denom);
        }
        return new double[]{a, b, c};
    }
}
