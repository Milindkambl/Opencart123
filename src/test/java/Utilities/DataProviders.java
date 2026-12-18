package Utilities;

import java.io.IOException;
import org.testng.annotations.DataProvider;

public class DataProviders {

    // DataProvider 1: Reads login test data from Opencart_LoginData.xlsx
    @DataProvider(name = "LoginData")
    public String[][] getData() throws IOException {

        // Path to your Excel file inside the testData folder
        String path = ".\\Testdata\\Opencart_LoginData.xlsx";

        // Create an object for ExcelUtility
        ExcelUtility xlutil = new ExcelUtility(path);

        int totalrows = xlutil.getRowCount("Sheet1");
        int totalcols = xlutil.getCellCount("Sheet1", 1);

        // Two-dimensional array to store Excel data (excluding header row)
        String logindata[][] = new String[totalrows][totalcols];

        for (int i = 1; i <= totalrows; i++) {       // Start from row 1 to skip header (row 0)
            for (int j = 0; j < totalcols; j++) {    // Columns start at index 0
                logindata[i - 1][j] = xlutil.getCellData("Sheet1", i, j);
            }
        }
        System.out.println("Excel path: " + path);
        System.out.println("Total rows: " + totalrows + " | Total cols: " + totalcols);
        return logindata;
    }

    // You can add DataProvider 2, 3, etc. here for other modules later
}