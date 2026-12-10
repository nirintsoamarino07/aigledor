package utilitaire;

import java.util.Properties;
import javax.activation.DataHandler;
import javax.activation.DataSource;
import javax.activation.FileDataSource;
import javax.mail.Authenticator;
import javax.mail.BodyPart;
import javax.mail.Multipart;
import javax.mail.PasswordAuthentication;
import javax.mail.Session;
import javax.mail.Transport;
import javax.mail.Message.RecipientType;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeBodyPart;
import javax.mail.internet.MimeMessage;
import javax.mail.internet.MimeMultipart;

public class EnvoiMailService {
   public static void envoiMail(String destinataire, String envoyeur, String objetMail, String textMail, String utilisateur, String mdp) throws Exception {
      try {
         String smtpHost = "192.168.1.104";
         Properties props = new Properties();
         props.put("mail.smtp.host", smtpHost);
         props.put("mail.smtp.auth", "true");
         Session session = Session.getDefaultInstance(props);
         session.setDebug(true);
         MimeMessage message = new MimeMessage(session);
         message.setFrom(new InternetAddress(envoyeur));
         message.addRecipient(RecipientType.TO, new InternetAddress(destinataire));
         message.setSubject(objetMail);
         message.setText(textMail);
         Transport tr = session.getTransport("smtp");
         tr.connect(smtpHost, 25, utilisateur, mdp);
         message.saveChanges();
         tr.sendMessage(message, message.getAllRecipients());
         tr.close();
      } catch (Exception ex) {
         ex.printStackTrace();
         throw ex;
      }
   }

   public static void envoiMailAvecPieceJointe(String destinataire, String envoyeur, String objetMail, String textMail, String[] pieces, String cheminServeur, final String utilisateur, final String mdp) throws Exception {
      try {
         String smtpHost = "192.168.1.104";
         Properties props = new Properties();
         props.put("mail.smtp.host", smtpHost);
         props.put("mail.smtp.auth", "true");
         Session session = Session.getInstance(props, new Authenticator() {
            protected PasswordAuthentication getPasswordAuthentication() {
               return new PasswordAuthentication(utilisateur, mdp);
            }
         });
         session.setDebug(true);
         MimeMessage message = new MimeMessage(session);
         message.setFrom(new InternetAddress(envoyeur));
         message.addRecipient(RecipientType.TO, new InternetAddress(destinataire));
         Multipart multipart = new MimeMultipart();
         BodyPart partieMessage = new MimeBodyPart();
         partieMessage.setText(textMail);
         multipart.addBodyPart(partieMessage);
         if (pieces != null && pieces.length > 0) {
            for(int i = 0; i < pieces.length; ++i) {
               BodyPart var21 = new MimeBodyPart();
               DataSource source = new FileDataSource(cheminServeur + "/" + pieces[i]);
               ((BodyPart)var21).setDataHandler(new DataHandler(source));
               ((BodyPart)var21).setFileName(pieces[i].replaceAll(".*/", ""));
               multipart.addBodyPart(var21);
            }
         }

         message.setSubject(objetMail);
         message.setContent(multipart);
         Transport.send(message);
         message.saveChanges();
      } catch (Exception ex) {
         ex.printStackTrace();
         throw ex;
      }
   }
}
