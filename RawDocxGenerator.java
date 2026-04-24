import java.io.FileOutputStream;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;
import java.io.File;

public class RawDocxGenerator {
    public static void main(String[] args) {
        try {
            File dir = new File("/workspace/report-system/data/templates");
            if (!dir.exists()) {
                dir.mkdirs();
            }
            
            String docxPath = "/workspace/report-system/data/templates/sample_template.docx";
            FileOutputStream fos = new FileOutputStream(docxPath);
            ZipOutputStream zos = new ZipOutputStream(fos);

            // [Content_Types].xml
            zos.putNextEntry(new ZipEntry("[Content_Types].xml"));
            String contentTypes = "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>\n" +
                "<Types xmlns=\"http://schemas.openxmlformats.org/package/2006/content-types\">\n" +
                "  <Default Extension=\"rels\" ContentType=\"application/vnd.openxmlformats-package.relationships+xml\"/>\n" +
                "  <Default Extension=\"xml\" ContentType=\"application/xml\"/>\n" +
                "  <Override PartName=\"/word/document.xml\" ContentType=\"application/vnd.openxmlformats-officedocument.wordprocessingml.document.main+xml\"/>\n" +
                "</Types>";
            zos.write(contentTypes.getBytes());
            zos.closeEntry();

            // _rels/.rels
            zos.putNextEntry(new ZipEntry("_rels/.rels"));
            String rels = "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>\n" +
                "<Relationships xmlns=\"http://schemas.openxmlformats.org/package/2006/relationships\">\n" +
                "  <Relationship Id=\"rId1\" Type=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument\" Target=\"word/document.xml\"/>\n" +
                "</Relationships>";
            zos.write(rels.getBytes());
            zos.closeEntry();

            // word/document.xml
            zos.putNextEntry(new ZipEntry("word/document.xml"));
            String documentXml = "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>\n" +
                "<w:document xmlns:w=\"http://schemas.openxmlformats.org/wordprocessingml/2006/main\">\n" +
                "  <w:body>\n" +
                "    <w:p><w:pPr><w:jc w:val=\"center\"/></w:pPr><w:r><w:rPr><w:b/><w:sz w:val=\"40\"/></w:rPr><w:t>{{title}}</w:t></w:r></w:p>\n" +
                "    <w:p/>\n" +
                "    <w:p><w:r><w:rPr><w:sz w:val=\"24\"/></w:rPr><w:t>报告生成日期：{{date}}</w:t></w:r></w:p>\n" +
                "    <w:p><w:r><w:rPr><w:sz w:val=\"24\"/></w:rPr><w:t>订阅ID：{{subscriptionId}}</w:t></w:r></w:p>\n" +
                "    <w:p/>\n" +
                "    <w:p><w:r><w:rPr><w:b/><w:sz w:val=\"28\"/></w:rPr><w:t>报告内容详情：</w:t></w:r></w:p>\n" +
                "    <w:p><w:r><w:rPr><w:sz w:val=\"24\"/></w:rPr><w:t>{{content}}</w:t></w:r></w:p>\n" +
                "  </w:body>\n" +
                "</w:document>";
            zos.write(documentXml.getBytes("UTF-8"));
            zos.closeEntry();

            zos.close();
            fos.close();
            System.out.println("Generated DOCX at: " + docxPath);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
