package hospital;

import java.text.SimpleDateFormat;
import java.util.Date;

// Small helper methods used in more than one class.
public class Utils {

    public static String formatDate(long millis) {
        SimpleDateFormat sdf = new SimpleDateFormat("dd-MM-yyyy hh:mm a");
        return sdf.format(new Date(millis));
    }
}
