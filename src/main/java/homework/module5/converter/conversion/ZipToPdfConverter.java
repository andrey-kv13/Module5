package homework.module5.converter.conversion;

import org.apache.pdfbox.io.IOUtils;
import org.apache.pdfbox.io.RandomAccessReadBuffer;
import org.apache.pdfbox.multipdf.PDFMergerUtility;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Component;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

@Component
public class ZipToPdfConverter implements FileConverter {

    private static final long MAX_TOTAL_SIZE = 100L * 1024 * 1024; // защита от zip-бомбы

    private final ObjectProvider<FileConverter> converters;

    public ZipToPdfConverter(ObjectProvider<FileConverter> converters) {
        this.converters = converters;
    }

    @Override
    public boolean supports(String fileName) {
        return fileName != null && fileName.toLowerCase().endsWith(".zip");
    }

    @Override
    public byte[] convert(byte[] input) throws Exception {
        List<byte[]> pdfs = new ArrayList<>();
        long total = 0;

        // ISO_8859_1 не падает на «кривых» именах (например, cp866 из Windows),
        // а расширение файла в имени всё равно ASCII
        try (ZipInputStream zip = new ZipInputStream(
                new ByteArrayInputStream(input), StandardCharsets.ISO_8859_1)) {

            ZipEntry entry;
            while ((entry = zip.getNextEntry()) != null) {
                String name = entry.getName();
                if (entry.isDirectory() || name.startsWith("__MACOSX/")) {
                    continue;
                }

                byte[] data = zip.readAllBytes();
                total += data.length;
                if (total > MAX_TOTAL_SIZE) {
                    throw new IllegalArgumentException("ZIP слишком большой после распаковки");
                }

                FileConverter converter = converters.orderedStream()
                        .filter(c -> c != this && c.supports(name))
                        .findFirst()
                        .orElse(null);

                if (converter == null) {
                    continue; // неподдерживаемый формат внутри архива пропускаем
                }
                pdfs.add(converter.convert(data));
            }
        }

        if (pdfs.isEmpty()) {
            throw new IllegalArgumentException("В архиве нет файлов поддерживаемых форматов");
        }
        return merge(pdfs);
    }

    private byte[] merge(List<byte[]> pdfs) throws Exception {
        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            PDFMergerUtility merger = new PDFMergerUtility();
            for (byte[] pdf : pdfs) {
                merger.addSource(new RandomAccessReadBuffer(pdf));
            }
            merger.setDestinationStream(out);
            merger.mergeDocuments(IOUtils.createMemoryOnlyStreamCache());
            return out.toByteArray();
        }
    }
}