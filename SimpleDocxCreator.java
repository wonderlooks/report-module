import java.io.FileOutputStream;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFParagraph;
import org.apache.poi.xwpf.usermodel.XWPFRun;
import org.apache.poi.xwpf.usermodel.ParagraphAlignment;
import java.io.File;

public class SimpleDocxCreator {
    public static void main(String[] args) {
        try {
            XWPFDocument document = new XWPFDocument();

            XWPFParagraph title = document.createParagraph();
            title.setAlignment(ParagraphAlignment.CENTER);
            XWPFRun titleRun = title.createRun();
            titleRun.setText("{{title}}");
            titleRun.setBold(true);
            titleRun.setFontSize(20);

            document.createParagraph();

            XWPFParagraph p1 = document.createParagraph();
            XWPFRun r1 = p1.createRun();
            r1.setText("报告生成日期：{{date}}");
            r1.setFontSize(12);

            XWPFParagraph p2 = document.createParagraph();
            XWPFRun r2 = p2.createRun();
            r2.setText("订阅ID：{{subscriptionId}}");
            r2.setFontSize(12);

            document.createParagraph();

            XWPFParagraph p3 = document.createParagraph();
            XWPFRun r3 = p3.createRun();
            r3.setText("报告内容详情：");
            r3.setBold(true);
            r3.setFontSize(14);

            XWPFParagraph p4 = document.createParagraph();
            XWPFRun r4 = p4.createRun();
            r4.setText("{{content}}");
            r4.setFontSize(12);

            File dir = new File("/workspace/report-system/data/templates");
            if (!dir.exists()) {
                dir.mkdirs();
            }
            
            FileOutputStream out = new FileOutputStream(new File("/workspace/report-system/data/templates/sample_template.docx"));
            document.write(out);
            out.close();
            document.close();
            
            System.out.println("Template docx created successfully!");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
