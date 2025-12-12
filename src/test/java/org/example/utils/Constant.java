package org.example.utils;


import net.serenitybdd.core.pages.PageObject;

public class Constant extends PageObject {
    public static long DOWNLOAD_DELAY = 20000;
    public static long MOUSE_CLICK_DELAY = 5000;
    public static long CLICK_DELAY = 25000;
    public static String configuration = "Configuration";
    static String userHome = System.getProperty("user.home");
    public static String downloadsPath = userHome + "\\Downloads\\";

    public static void waitfor(long millSeconds) {
        try {
            Thread.sleep(millSeconds);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
