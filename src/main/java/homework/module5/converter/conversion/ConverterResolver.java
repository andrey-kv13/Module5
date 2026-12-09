package homework.module5.converter.conversion;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class ConverterResolver {

    private final List<FileConverter> converters;

    public byte[] convert(String filename, byte[] input) throws Exception {
        for (FileConverter converter : converters) {
            if (converter.supports(filename)) {
                return converter.convert(input);
            }
        }
        throw new IllegalArgumentException("Конвертер для " + filename + " не поддерживается");
    }
}
