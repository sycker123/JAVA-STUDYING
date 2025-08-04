import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;

public class 시험용 {

    public static void main(String[] args) {
        // 2가지 요청 파라미터 세트
        String[][] requestParamsList = {
            {"20250721", "0500", "60", "127"},  // 서울 (예시 좌표)
            {"20250721", "1100", "55", "124"}   // 부산 (예시 좌표)
        };

        for (String[] params : requestParamsList) {
            try {
                // 서비스 키
                String serviceKey ="dTi49reKFtpHGxGYUh1wLnwd0snUoahFFqMscUix7Cxqe401s6BDlpOwX21MMeIIf%2FyLKFZv6L%2F3oVz1CJfiAw%3D%3D";

                // 파라미터 설정
                String baseDate = params[0];
                String baseTime = params[1];
                String nx = params[2];
                String ny = params[3];

                // 요청 URL 조립
                StringBuilder urlBuilder = new StringBuilder("https://apis.data.go.kr/1360000/VilageFcstInfoService_2.0/getVilageFcst");
                urlBuilder.append("?" + URLEncoder.encode("serviceKey", "UTF-8") + "=" + serviceKey);
                urlBuilder.append("&" + URLEncoder.encode("pageNo", "UTF-8") + "=1");
                urlBuilder.append("&" + URLEncoder.encode("numOfRows", "UTF-8") + "=10");
                urlBuilder.append("&" + URLEncoder.encode("dataType", "UTF-8") + "=JSON");
                urlBuilder.append("&" + URLEncoder.encode("base_date", "UTF-8") + "=" + baseDate);
                urlBuilder.append("&" + URLEncoder.encode("base_time", "UTF-8") + "=" + baseTime);
                urlBuilder.append("&" + URLEncoder.encode("nx", "UTF-8") + "=" + nx);
                urlBuilder.append("&" + URLEncoder.encode("ny", "UTF-8") + "=" + ny);

                URL url = new URL(urlBuilder.toString());
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("GET");
                conn.setRequestProperty("Content-type", "application/json");

                System.out.println("응답 코드: " + conn.getResponseCode());

                BufferedReader rd;
                if (conn.getResponseCode() >= 200 && conn.getResponseCode() <= 300) {
                    rd = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                } else {
                    rd = new BufferedReader(new InputStreamReader(conn.getErrorStream()));
                }

                StringBuilder sb = new StringBuilder();
                String line;
                while ((line = rd.readLine()) != null) {
                    sb.append(line).append("\n");
                }
                rd.close();
                conn.disconnect();

                // 응답 출력
                System.out.println("=== 요청 결과 (" + baseDate + " " + baseTime + ", 좌표: " + nx + "," + ny + ") ===");
                System.out.println(sb.toString());

            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }
}
