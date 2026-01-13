package in.codifi.reports.utility;

import io.quarkus.logging.Log;
import io.quarkus.mailer.Mail;
import io.quarkus.mailer.Mailer;
import org.eclipse.microprofile.config.inject.ConfigProperty;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.List;

@ApplicationScoped
public class EmailService {

    @Inject
    Mailer mailer;

    @ConfigProperty(name = "mail.setting.cc.email", defaultValue = "")
    String ccEmail;

    @ConfigProperty(name = "mail.setting.bcc.email", defaultValue = "")
    String bccEmail;

    public boolean emailSend(
            String emailId,
            String mailSubject,
            String mailBody,
            byte[] stream,
            String fileName,
            String fileFormats
    ) {
        try {
            List<String> toEmail = List.of(emailId);

            List<String> cc = ccEmail.isBlank()
                    ? List.of()
                    : List.of(ccEmail.split(","));

            List<String> bcc = bccEmail.isBlank()
                    ? List.of()
                    : List.of(bccEmail.split(","));

            List<MailAttachment> attachments = List.of(
                    new MailAttachment(stream, fileName, fileFormats)
            );

            sendEmail(
                    toEmail,
                    cc,
                    bcc,
                    mailSubject,
                    mailBody,
                    attachments
            );

            return true;
        } catch (Exception ex) {
            Log.error("Email sending failed", ex);
            ex.printStackTrace();
            return false;
        }
    }

    public void sendMail(String to, String subject, String body, boolean isHtml) {
        Mail mail = Mail.withText(to, subject, body);
        if (isHtml) {
            mail = Mail.withHtml(to, subject, body);
        }
        mailer.send(mail);
    }

    public void sendEmail(
            List<String> to,
            List<String> cc,
            List<String> bcc,
            String subject,
            String body,
            List<MailAttachment> attachments
    ) {
        Mail mail = new Mail();
        mail.setTo(to);
        mail.setCc(cc);
        mail.setBcc(bcc);
        mail.setSubject(subject);
        mail.setHtml(body);

        if (attachments != null) {
            attachments.forEach(att ->
                    mail.addAttachment(
                            att.getFileName(),
                            att.getData(),
                            att.getFileFormat()
                    )
            );
        }
        try {
            mailer.send(mail);
        } catch(Exception e){
            e.printStackTrace();
        }
    }

}