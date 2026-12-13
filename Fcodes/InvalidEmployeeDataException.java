/** Used when employee registration or employee record data is invalid. */
public class InvalidEmployeeDataException extends Exception {
    public InvalidEmployeeDataException(String message) {
        super(message);
    }
}
