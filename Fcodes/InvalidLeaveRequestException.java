/** Used when a leave request contains invalid or incomplete information. */
public class InvalidLeaveRequestException extends Exception {
    public InvalidLeaveRequestException(String message) {
        super(message);
    }
}
