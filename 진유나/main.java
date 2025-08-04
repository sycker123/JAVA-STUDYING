import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;

import com.google.gson.Gson;

public class main {

    public static void main(String[] args) {
        String[][] requestParamsList = {
            {"20250721", "0500", "60", "127"}, 
            {"20250721", "1100", "55", "124"}   
        };

        for (String[] params : requestParamsList) {
            try {
                String serviceKey = "dTi49...";
                String baseDate = params[0];
                String baseTime = params[1];
                String nx = params[2];
                String ny = params[3];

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

                // JSON 문자열 → 객체로 파싱
                String json = sb.toString();
                Gson gson = new Gson();
                main weatherData = gson.fromJson(json, main.class);

                System.out.println("=== 요청 결과 (" + baseDate + " " + baseTime + ", 좌표: " + nx + "," + ny + ") ===");

                if (weatherData != null && weatherData.response != null && weatherData.response.body != null &&
                    weatherData.response.body.items != null && weatherData.response.body.items.item != null) {

                    for (main.Item item : weatherData.response.body.items.item) {
                        System.out.println("카테고리: " + item.category);
                        System.out.println("예보 날짜: " + item.fcstDate);
                        System.out.println("예보 시간: " + item.fcstTime);
                        System.out.println("예보 값: " + item.fcstValue);
                        System.out.println("-------------------------");

                        // ===== DB 저장 =====
                        try {
                            String urlDB = "jdbc:mysql://localhost:3306/your_db_name";  // DB 이름 바꿔줘
                            String user = "your_user";   // 사용자 이름
                            String pw = "your_password"; // 비밀번호

                            Connection con = DriverManager.getConnection(urlDB, user, pw);

                            String sql = "INSERT INTO weather_forecast (base_date, base_time, nx, ny, category, fcst_date, fcst_time, fcst_value) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
                            PreparedStatement ps = con.prepareStatement(sql);
                            ps.setString(1, baseDate);
                            ps.setString(2, baseTime);
                            ps.setInt(3, Integer.parseInt(nx));
                            ps.setInt(4, Integer.parseInt(ny));
                            ps.setString(5, item.category);
                            ps.setString(6, item.fcstDate);
                            ps.setString(7, item.fcstTime);
                            ps.setString(8, item.fcstValue);

                            ps.executeUpdate();
                            ps.close();
                            con.close();

                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                        // ==================
                    }
                }

            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }
}

