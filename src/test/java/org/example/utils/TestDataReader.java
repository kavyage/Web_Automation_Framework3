package org.example.utils;

import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;
import java.util.Properties;

/*************************
 * purpose: reading input file
 *****************************/
public class TestDataReader {
    private Properties prop;

    public Properties init_prop() {
        prop = new Properties();
        try {
//          FileInputStream inputFile = new FileInputStream("src/test/resources/testdata/LoginPageTestData.properties");
//            prop.load(inputFile);
            prop.load(new FileReader("src/test/resources/testdata/filename.properties"));
            prop.load(new FileReader("src/test/resources/testdata/filename.properties"));
        } catch (FileNotFoundException e) {
            e.printStackTrace();
        } catch (IOException e) {
            e.printStackTrace();
        }
        return prop;
    }
}
