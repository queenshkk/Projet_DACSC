//Auteur : HENDRICK Samuel                                                                                              
//Projet : JAVA                               
//Date de la création : 02/12/2020

package hepl.faad.mail;

import javax.activation.DataHandler;
import javax.activation.DataSource;
import javax.activation.FileDataSource;
import javax.mail.*;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeBodyPart;
import javax.mail.internet.MimeMessage;
import javax.mail.internet.MimeMultipart;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.Date;
import java.util.List;
import java.util.Properties;

public class MailHelper {
    private String _userAdresse;
    private String _password;
    private Session session;
    private Folder folder;
    private Store store;
    public synchronized void SendMail(String contact, String subject, String content, List<File> files) throws MessagingException, IOException {
        Properties props = new Properties();

        FileInputStream input = new FileInputStream("mail.properties");
        props.load(input);
        input.close();

        props.put("mail.smtp.host", "smtp.gmail.com");
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.port", "587");
        props.put("mail.smtp.starttls.enable", "true");
        props.put("mail.smtp.starttls.required", "true");

        String user = props.getProperty("mail.user");
        String password = props.getProperty("mail.password");

        Session session = Session.getInstance(props, new Authenticator() {
            @Override
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(user, password);
            }
        });

        MimeMessage msg = new MimeMessage(session);

        msg.setFrom(new InternetAddress(user));
        msg.setRecipient(Message.RecipientType.TO, new InternetAddress(contact));
        msg.setSubject(subject);
        msg.setSentDate(new Date());

        if (files == null || files.isEmpty()) {
            msg.setText(content);
        } else {
            Multipart multipart = new MimeMultipart();
            MimeBodyPart mimeBodyPart = new MimeBodyPart();
            mimeBodyPart.setText(content);
            multipart.addBodyPart(mimeBodyPart);

            for (File attachedFile : files) {
                mimeBodyPart = new MimeBodyPart();
                DataSource source = new FileDataSource(attachedFile);
                mimeBodyPart.setDataHandler(new DataHandler(source));
                mimeBodyPart.setFileName(attachedFile.getName());
                multipart.addBodyPart(mimeBodyPart);
            }
            msg.setContent(multipart);
        }

        Transport.send(msg);
        System.out.println("Message envoyé");
    }

    public synchronized Message[] ReceiveMail() throws MessagingException, IOException {
        Properties props = new Properties();

        FileInputStream input = new FileInputStream("mail.properties");
        props.load(input);
        input.close();

        set_userAdresse(props.getProperty("mail.user"));
        set_password(props.getProperty("mail.password"));

        props.put("mail.pop3s.host", "pop.gmail.com");
        props.put("mail.store.protocol", "pop3s");
        props.put("mail.pop3s.port", "995");
        props.put("mail.pop3s.ssl.enable", "true");
        props.put("mail.pop3s.ssl.checkserveridentity", "true");

        session = Session.getInstance(props, null);

        CloseFolder();
        OpenFolder();

        return folder.getMessages();
    }

    public synchronized void InitFolder() throws MessagingException {
        store = session.getStore("pop3s");
        store.connect("pop.gmail.com", _userAdresse, _password);
        folder = store.getFolder("INBOX");
    }

    public synchronized void OpenFolder() throws MessagingException {
        if (folder == null) {
            InitFolder();
        }

        folder.open(Folder.READ_ONLY);
    }

    public synchronized void CloseFolder() throws MessagingException {
        try {
            if (folder != null && folder.isOpen()) {
                folder.close(false);
            }
        }
        finally {
            if (store != null && store.isConnected()) {
                store.close();
            }

            folder = null;
            store = null;
        }
    }

    public void set_userAdresse(String _userAdresse) {
        this._userAdresse = _userAdresse;
    }

    public void set_password(String _password) {
        this._password = _password;
    }
}
