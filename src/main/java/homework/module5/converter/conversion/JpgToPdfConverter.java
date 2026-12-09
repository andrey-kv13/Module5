package homework.module5.converter.conversion;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.graphics.image.PDImageXObject;
import org.springframework.stereotype.Component;

import java.io.ByteArrayOutputStream;

@Component
public class JpgToPdfConverter implements FileConverter {

    @Override
    public boolean supports(String fileName) {
        if (fileName == null) {
            return false;
        }
        String name = fileName.toLowerCase();
        return name.endsWith(".jpg") || name.endsWith(".jpeg");
    }

    @Override
    public byte[] convert(byte[] input) throws Exception {
        try (PDDocument doc = new PDDocument();
             ByteArrayOutputStream out = new ByteArrayOutputStream()) {

            PDImageXObject image = PDImageXObject.createFromByteArray(doc, input, "image.jpg");

            PDPage page = new PDPage(new PDRectangle(image.getWidth(), image.getHeight()));
            doc.addPage(page);

            try (PDPageContentStream cs = new PDPageContentStream(doc, page)) {
                cs.drawImage(image, 0, 0);
            }

            doc.save(out);
            return out.toByteArray();
        }
    }
}