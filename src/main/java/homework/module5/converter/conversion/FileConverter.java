package homework.module5.converter.conversion;

public interface FileConverter {
    boolean supports(String filename);
    byte[] convert(byte[] input) throws Exception;
}
