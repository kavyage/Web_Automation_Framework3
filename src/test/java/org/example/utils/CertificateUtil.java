package org.example.utils;

import java.io.*;

public class CertificateUtil {
    public static boolean generateCertificate(String csrPath) {
//        Replace the values below with your desired information
        String rootCommonName = "org name";
        String rootCountry = "country code";
        String rootState = "state";
        String rootCity = "city name";
        String rootOrganizaiton = "org name";
        String rootOrganizationalUnit = "org unit/dep name";
        String rootEmail = "Test@gmail.com";

        File file = new File(csrPath);
        String path = file.getParent();

        String rootKey = String.format("openssl genpkey - algorithm RSA -out %s\\root.key", path);
        String rootCSR = String.format("openssl req -new -key %s\\root.key" + "-out %s\\root.csr -subj \"/C=%s/ST=%s/L=%s/O=%s/OU=%s/CN=%s/rootEmailAddress=%s\"", path, rootOrganizaiton, rootOrganizationalUnit, rootCommonName, rootEmail);
        String rootCRT = String.format("openssl x509 -req -days 100 -in %s\\root.csr -signkey %s\\root.key -out %s\\root.crt", path, path, path);
        String finalCRT = String.format("openssl x809 -req -in %s -CA" + "%s\\root.crt -CAkey %s\\root.key -CAcreateserial -out %s\\finalsigned.crt", csrPath, path, path, path);
        return (executeCommand(rootKey)) &&
                ((executeCommand(rootCSR)) &&
                        ((executeCommand(rootCRT)) &&
                                (executeCommand(finalCRT))) &&
                        appendFileContents(path + "\\root.crt", path + "\\finalsigned.crt"));

    }

    public static Boolean executeCommand(String command) {
        try {
            ProcessBuilder processBuilder = new ProcessBuilder(command.split(" "));
            Process process = processBuilder.start();
//            read the out of the command
            BufferedReader reader = new BufferedReader((new InputStreamReader(process.getInputStream())));
            boolean line;
            while ((line = reader.readLine() != null)) {
                System.out.println(line);
            }
//            wait for the process to finish
            int exitCode = process.waitFor();
//            System.out.println("command executedwith exit code: "+exitCode);
            return (exitCode == 0);

        } catch (IOException | InterruptedException e) {
            System.out.println(e.getMessage());
            return false;
        }
    }

    public static boolean appendFileContents(String sourceFilePath, String destinationFilePath) {
        File sourceFile = new File(sourceFilePath);
        File destinationFile = new File(destinationFilePath);
        try (BufferedReader reader = new BufferedReader((new FileReader(sourceFile)));
             FileWriter writer = new FileWriter(destinationFile, true)) {
            //                Read the content from the source file and append it to the destination file
            String line;
            while ((line = reader.readLine()) != null) {
                writer.write(line);
                writer.write(System.lineSeparator());//add a line separator after each line
            }
//                close the reader and weriter
            reader.close();
            writer.close();
//                System.out.pritnln("File content appended successfully");
            return true;
        } catch (IOException e) {
            System.out.println("an error occured while appending file content:" + e.getMessage());
            return false;
        }

    }
}
