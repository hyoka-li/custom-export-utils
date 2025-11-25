package Utils;

import org.apache.poi.xssf.usermodel.XSSFColor;

public class ExcelColorUtils {

    public static XSSFColor fromHex(String hex) {
        if (hex.startsWith("#")) {
            hex = hex.substring(1);
        }
        if (hex.length() != 6) {
            throw new IllegalArgumentException("Invalid HEX color: " + hex);
        }
        byte r = (byte) Integer.parseInt(hex.substring(0, 2), 16);
        byte g = (byte) Integer.parseInt(hex.substring(2, 4), 16);
        byte b = (byte) Integer.parseInt(hex.substring(4, 6), 16);
        return new XSSFColor(new byte[]{r, g, b}, null);
    }

    public static XSSFColor fromRGB(int r, int g, int b) {
        return new XSSFColor(new byte[]{
                (byte) r,
                (byte) g,
                (byte) b
        }, null);
    }

    public static XSSFColor fromRGB(int[] rgb) {
        return fromRGB(rgb[0], rgb[1], rgb[2]);
    }

    public static XSSFColor fromRGB(byte[] rgb) {
        if (rgb == null || rgb.length != 3) {
            throw new IllegalArgumentException("RGB byte array must have length 3");
        }
        return new XSSFColor(rgb, null);
    }
}
