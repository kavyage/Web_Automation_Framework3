package org.example.utils;

import org.apache.log4j.PropertyConfigurator;

public class Log4j {
    //    constructor to read log4j properties file
    public Log4j() {
        PropertyConfigurator.configure("src/test/resources/log4j.properties");
    }
}
