package nz.ac.vuw.swen301.tuts.log4j;

import org.apache.log4j.Logger;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.text.DateFormat;
import java.text.NumberFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * The purpose of this class is to read and merge financial transactions and
 * print a summary consisting of the total amount, the highest amount and
 * the number of transactions.  This version replaces all System.out/err
 * calls with log4j logging.  Two loggers are used:
 *
 * <ul>
 *   <li><strong>FILE</strong> – used for events related to reading the
 *   CSV files.  Messages logged here are sent to both the console and
 *   the log file, as configured in <code>log4j.properties</code>.</li>
 *   <li><strong>TRANSACTIONS</strong> – used for the final summary of
 *   transactions.  Messages logged here are only printed to the
 *   console.</li>
 * </ul>
 */
public class MergeTransactions {

    /** Logger for file operations. */
    private static final Logger fileLogger = Logger.getLogger("FILE");

    /** Logger for summary output. */
    private static final Logger transactionLogger = Logger.getLogger("TRANSACTIONS");

    private static final DateFormat DATE_FORMAT = new SimpleDateFormat("dd-MM-yyyy");
    private static final NumberFormat CURRENCY_FORMAT = NumberFormat.getCurrencyInstance(Locale.getDefault());

    public static void main(String[] args) {
        List<Purchase> transactions = new ArrayList<>();

        // read data from 4 files; one of these is intentionally missing to
        // trigger a warning log entry
        readData("transactions1.csv", transactions);
        readData("transactions2.csv", transactions);
        readData("transactions3.csv", transactions);
        readData("transactions4.csv", transactions);

        // print some info for the user using the TRANSACTIONS logger
        transactionLogger.info(transactions.size() + " transactions imported");
        transactionLogger.info("total value: " + CURRENCY_FORMAT.format(computeTotalValue(transactions)));
        transactionLogger.info("max value: " + CURRENCY_FORMAT.format(computeMaxValue(transactions)));
    }

    private static double computeTotalValue(List<Purchase> transactions) {
        double v = 0.0;
        for (Purchase p : transactions) {
            v += p.getAmount();
        }
        return v;
    }

    private static double computeMaxValue(List<Purchase> transactions) {
        double v = 0.0;
        for (Purchase p : transactions) {
            v = Math.max(v, p.getAmount());
        }
        return v;
    }

    // read transactions from a file, and add them to a list
    private static void readData(String fileName, List<Purchase> transactions) {
        File file = new File(fileName);
        String line = null;

        // print info for user: INFO level event for file import
        fileLogger.info("import data from " + fileName);
        BufferedReader reader = null;
        try {
            reader = new BufferedReader(new FileReader(file));
            while ((line = reader.readLine()) != null) {
                String[] values = line.split(",");
                Purchase purchase = new Purchase(
                        values[0].trim(),
                        Double.parseDouble(values[1].trim()),
                        DATE_FORMAT.parse(values[2].trim())
                );
                transactions.add(purchase);
                // this is for debugging only: DEBUG level event
                fileLogger.debug("imported transaction " + purchase);
            }
        } catch (IOException x) {
            if (x instanceof java.io.FileNotFoundException) {
                // print warning
                fileLogger.warn("file " + fileName + " does not exist - skip", x);
            } else {
                // print error message and details
                fileLogger.error("problem reading file " + fileName, x);
            }
        } catch (ParseException x) {
            // happens if date parsing fails
            fileLogger.error("cannot parse date from string - please check whether syntax is correct: " + line, x);
        } catch (NumberFormatException x) {
            // happens if double parsing fails
            fileLogger.error("cannot parse double from string - please check whether syntax is correct: " + line, x);
        } catch (Exception x) {
            // any other exception
            fileLogger.error("exception reading data from file " + fileName + ", line: " + line, x);
        } finally {
            try {
                if (reader != null) {
                    reader.close();
                }
            } catch (IOException e) {
                // print error message and details
                fileLogger.error("cannot close reader used to access " + fileName, e);
            }
        }
    }
}