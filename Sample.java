import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;
import java.io.FileReader;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.math.MathContext;
import java.util.ArrayList;
import java.util.List;

public class ShamirSecret {

    static BigInteger decodeValue(String base, String value) {
        return new BigInteger(value, Integer.parseInt(base));
    }

    static BigDecimal lagrangeAtZero(List<BigInteger[]> points) {
        int k = points.size();
        BigDecimal result = BigDecimal.ZERO;
        MathContext mc = new MathContext(100);

        for (int i = 0; i < k; i++) {
            BigDecimal xi = new BigDecimal(points.get(i)[0]);
            BigDecimal yi = new BigDecimal(points.get(i)[1]);

            BigDecimal num = BigDecimal.ONE;
            BigDecimal den = BigDecimal.ONE;

            for (int j = 0; j < k; j++) {
                if (i == j) continue;
                BigDecimal xj = new BigDecimal(points.get(j)[0]);
                num = num.multiply(xj.negate(), mc);
                den = den.multiply(xi.subtract(xj), mc);
            }

            result = result.add(yi.multiply(num.divide(den, mc), mc), mc);
        }

        return result;
    }

    static void solveFromFile(String filename) throws Exception {
        System.out.println("Reading from: " + filename);

        JSONParser parser = new JSONParser();
        // FileReader reads the JSON file from disk
        JSONObject root = (JSONObject) parser.parse(new FileReader(filename));

        JSONObject keys = (JSONObject) root.get("keys");
        int n = Integer.parseInt(keys.get("n").toString());
        int k = Integer.parseInt(keys.get("k").toString());

        System.out.println("n = " + n + ", k = " + k);

        List<BigInteger[]> points = new ArrayList<>();

        for (Object key : root.keySet()) {
            String keyStr = key.toString();
            if (keyStr.equals("keys")) continue;

            int x = Integer.parseInt(keyStr);
            JSONObject point = (JSONObject) root.get(keyStr);
            String base = point.get("base").toString();
            String value = point.get("value").toString();

            BigInteger y = decodeValue(base, value);
            System.out.println("Point: x = " + x + ", y = " + y);
            points.add(new BigInteger[]{BigInteger.valueOf(x), y});

            if (points.size() == k) break;
        }

        BigDecimal secret = lagrangeAtZero(points);
        System.out.println("Secret (constant c) = " + secret.toBigInteger());
        System.out.println("----------------------------");
    }

    public static void main(String[] args) throws Exception {
        solveFromFile("input1.json");
        solveFromFile("input2.json");
    }
}