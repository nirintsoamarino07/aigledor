package chatbot;

import java.net.URLEncoder;
import java.util.Properties;
import javax.mail.Authenticator;
import javax.mail.Message;
import javax.mail.Multipart;
import javax.mail.PasswordAuthentication;
import javax.mail.Session;
import javax.mail.Transport;
import javax.mail.Message.RecipientType;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeBodyPart;
import javax.mail.internet.MimeMessage;
import javax.mail.internet.MimeMultipart;

public class ReportMailer {
   public static void sendReportEmail(final String from, final String password, String to, String iaResp, String chartConfig) throws Exception {
      String host = "smtp.gmail.com";
      Properties props = new Properties();
      props.put("mail.smtp.auth", "true");
      props.put("mail.smtp.starttls.enable", "true");
      props.put("mail.smtp.host", host);
      props.put("mail.smtp.port", "587");
      Session session = Session.getInstance(props, new Authenticator() {
         protected PasswordAuthentication getPasswordAuthentication() {
            return new PasswordAuthentication(from, password);
         }
      });
      String chartUrl = "https://quickchart.io/chart?c=" + URLEncoder.encode(chartConfig, "UTF-8");
      String htmlContent = "<p>" + iaResp + "</p><p><b>Chart:</b></p><img src='" + chartUrl + "' alt='Chart'/>";
      Message message = new MimeMessage(session);
      message.setFrom(new InternetAddress(from));
      message.setRecipients(RecipientType.TO, InternetAddress.parse(to));
      message.setSubject("Async Reports");
      MimeBodyPart htmlPart = new MimeBodyPart();
      htmlPart.setContent(htmlContent, "text/html; charset=utf-8");
      Multipart multipart = new MimeMultipart();
      multipart.addBodyPart(htmlPart);
      message.setContent(multipart);
      Transport.send(message);
   }
}
