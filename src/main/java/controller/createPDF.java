package controller;
import com.lowagie.text.*;

import com.lowagie.text.pdf.PdfWriter;
import data.DataStorage;
import data.PlayerPositions;
import workout.GenerateReport;

import java.io.FileOutputStream;

public class createPDF {
    /**
     * creates a pdf report summarizing the user's workout data and saves it to a specific file path
     *
     * this method pulls the user's workout plan, stats and skill history and formats them
     * into a nicely structured PDF
     * uses the GenerateReport object to grab all relevant info put it into the pdf file
     * @param filepath full file path where pdf should be saved
     * @param report the {@code GenerateReport} object containing all the data to print
      */
    public static void saveUserReport(String filepath, GenerateReport report) {
        try {
            Document document = new Document();
            PdfWriter.getInstance(document, new FileOutputStream(filepath));
            document.open();

            // Beginning of the report
            document.add(new Paragraph("\n============================================================="));
            document.add(new Paragraph("                      USER TRAINING REPORT                    "));
            document.add(new Paragraph("============================================================="));
            document.add(new Paragraph( "USERNAME :" + report.getUsername()));
            document.add(new Paragraph( "STARTING LEVEL :" + report.getSkillLevel()));
            document.add(new Paragraph( "GOAL LEVEL :" + report.getGoalLevel()));
            document.add(new Paragraph( "WORKOUT PLAN :" + report.getPosition().getPositionName()));
            document.add(new Paragraph( "FREQUENCY :" + report.getrawFrequency()));
            document.add(new Paragraph( "DURATION(MINUTES) :" + report.getDuration()));
            document.add(new Paragraph("")); //new line
            document.add(new Paragraph("\n============================================================"));
            document.add(new Paragraph("Training History "));
            document.add(new Paragraph("---------------------------------------------------------------"));
            String[] skillareas = PlayerPositions.skillNames(report.getPosition().getPositionName());
            String userfile = "src/main/java/data/users.csv";
            for (String skill : skillareas) {
                String entry = DataStorage.getUserDirect(userfile,report.getUsername(),skill);
                if (entry != null && !entry.equals("N/A")) {
                    String[] parts = entry.split(" ");
                    if (parts.length >= 2) {
                        String percentage = parts[0];
                        String date = parts[1];
                        document.add(new Paragraph(date + " -" + java.time.LocalDate.now() + "    |    "+ skill +"    |    " + percentage));

                    }
                }
            }
            document.close();
            System.out.println("PDF saved to: " + filepath);

       }catch (Exception e) {
            e.printStackTrace();
        }
    }
}
