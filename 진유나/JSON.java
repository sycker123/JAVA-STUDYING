import java.util.List;

public class JSON {
    public Response response;

    public static class Response {
        public Header header;
        public Body body;
    }

    public static class Header {
        public String resultCode;
        public String resultMsg;
    }

    public static class Body {
        public Items items;
    }

    public static class Items {
        public List<Item> item;
    }

    public static class Item {
        public String category;
        public String fcstDate;
        public String fcstTime;
        public String fcstValue;
    }
}
