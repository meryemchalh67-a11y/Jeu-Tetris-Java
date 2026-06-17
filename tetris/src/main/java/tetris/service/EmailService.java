package tetris.service;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Properties;
import java.util.Set;

import javax.mail.Authenticator;
import javax.mail.Message;
import javax.mail.PasswordAuthentication;
import javax.mail.Session;
import javax.mail.Transport;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeMessage;

public class EmailService {

    private static Properties chargerConfig() {
        Properties p = new Properties();
        for (Path configPath : getConfigCandidates()) {
            if (!Files.isRegularFile(configPath)) continue;
            try (InputStream in = Files.newInputStream(configPath)) {
                p.load(in);
                return p;
            } catch (IOException e) {
                System.err.println("Erreur lecture email.properties : " + e.getMessage());
            }
        }
        System.err.println("email.properties introuvable - emails desactives.");
        return null;
    }

    private static List<Path> getConfigCandidates() {
        Set<Path> candidates = new LinkedHashSet<>();
        candidates.add(Path.of("email.properties").toAbsolutePath().normalize());

        try {
            Path codePath = Path.of(EmailService.class.getProtectionDomain()
                .getCodeSource()
                .getLocation()
                .toURI());
            Path appDir = Files.isRegularFile(codePath) ? codePath.getParent() : codePath;
            if (appDir != null) {
                candidates.add(appDir.resolve("email.properties").toAbsolutePath().normalize());
                Path parent = appDir.getParent();
                if (parent != null) {
                    candidates.add(parent.resolve("email.properties").toAbsolutePath().normalize());
                }
            }
        } catch (Exception ignored) {
            // Current working directory is enough for normal jar runs.
        }

        return new ArrayList<>(candidates);
    }

    public static void envoyerConfirmation(String destinataire, String pseudo) {
        Properties config = chargerConfig();
        if (config == null) return;

        String expediteur = config.getProperty("mail.from", "").trim();
        String motDePasse = config.getProperty("mail.password", "").replaceAll("\\s+", "");
        if (expediteur.isEmpty() || motDePasse.isEmpty()) {
            System.err.println("Identifiants email manquants dans email.properties.");
            return;
        }

        Properties props = new Properties();
        props.put("mail.smtp.auth",            "true");
        props.put("mail.smtp.ssl.enable", "true");
        props.put("mail.smtp.host",            "smtp.gmail.com");
        props.put("mail.smtp.port",            "587");

        Session session = Session.getInstance(props, new Authenticator() {
            @Override
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(expediteur, motDePasse);
            }
        });

        try {
            Message msg = new MimeMessage(session);
            msg.setFrom(new InternetAddress(expediteur, "Tetris Game"));
            msg.setRecipients(Message.RecipientType.TO, InternetAddress.parse(destinataire));
            msg.setSubject("Bienvenue sur Tetris, " + pseudo + " !");
            msg.setText(
                "Bonjour " + pseudo + ",\n\n" +
                "Votre compte Tetris a ete cree avec succes !\n\n" +
                "Email : " + destinataire + "\n\n" +
                "Bonne partie !\n" +
                "L'equipe Tetris"
            );
            Transport.send(msg);
            System.out.println("Email de confirmation envoye a " + destinataire);
        } catch (Exception e) {
            System.err.println("Erreur envoi email : " + e.getMessage());
        }
    }
}
