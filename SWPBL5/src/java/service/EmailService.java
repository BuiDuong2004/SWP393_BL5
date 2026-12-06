package service;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.Writer;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Base64;
import javax.net.ssl.SSLSocketFactory;

/** Sends transactional mail through Gmail SMTP over implicit TLS. */
public class EmailService {
    private static final String SMTP_HOST = "smtp.gmail.com";
    private static final int SMTP_PORT = 465;

    public void sendPasswordResetCode(String recipient, String code) throws IOException {
        String sender = System.getenv("DSCC_SMTP_EMAIL");
        String appPassword = System.getenv("DSCC_SMTP_APP_PASSWORD");
        if (sender == null || sender.trim().isEmpty() || appPassword == null || appPassword.trim().isEmpty()) {
            throw new IllegalStateException("Email chưa được cấu hình. Cần đặt DSCC_SMTP_EMAIL và DSCC_SMTP_APP_PASSWORD.");
        }
        sender = sender.trim();
        appPassword = appPassword.replaceAll("\\s+", "");

        try (Socket socket = ((SSLSocketFactory) SSLSocketFactory.getDefault()).createSocket(SMTP_HOST, SMTP_PORT);
                BufferedReader reader = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
                Writer writer = new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8)) {
            socket.setSoTimeout(15000);
            expect(reader, 220);
            command(reader, writer, "EHLO dscc.local", 250);
            command(reader, writer, "AUTH LOGIN", 334);
            command(reader, writer, Base64.getEncoder().encodeToString(sender.getBytes(StandardCharsets.UTF_8)), 334);
            command(reader, writer, Base64.getEncoder().encodeToString(appPassword.getBytes(StandardCharsets.UTF_8)), 235);
            command(reader, writer, "MAIL FROM:<" + sender + ">", 250);
            command(reader, writer, "RCPT TO:<" + recipient + ">", 250, 251);
            command(reader, writer, "DATA", 354);

            String subject = Base64.getEncoder().encodeToString("Mã đặt lại mật khẩu DSCC".getBytes(StandardCharsets.UTF_8));
            String body = "Mã xác nhận đặt lại mật khẩu của bạn là: " + code
                    + "\nMã có hiệu lực trong 10 phút. Nếu bạn không yêu cầu, hãy bỏ qua email này.";
            String encodedBody = Base64.getMimeEncoder(76, "\r\n".getBytes(StandardCharsets.US_ASCII))
                    .encodeToString(body.getBytes(StandardCharsets.UTF_8));
            String message = "From: DSCC Care Center <" + sender + ">\r\n"
                    + "To: <" + recipient + ">\r\n"
                    + "Date: " + DateTimeFormatter.RFC_1123_DATE_TIME.format(ZonedDateTime.now(ZoneOffset.UTC)) + "\r\n"
                    + "Subject: =?UTF-8?B?" + subject + "?=\r\n"
                    + "MIME-Version: 1.0\r\n"
                    + "Content-Type: text/plain; charset=UTF-8\r\n"
                    + "Content-Transfer-Encoding: base64\r\n\r\n"
                    + encodedBody + "\r\n.\r\n";
            writer.write(message);
            writer.flush();
            expect(reader, 250);
            command(reader, writer, "QUIT", 221);
        }
    }

    private void command(BufferedReader reader, Writer writer, String command, int... expectedCodes) throws IOException {
        writer.write(command + "\r\n");
        writer.flush();
        expect(reader, expectedCodes);
    }

    private void expect(BufferedReader reader, int... expectedCodes) throws IOException {
        String line;
        int responseCode;
        do {
            line = reader.readLine();
            if (line == null || line.length() < 3) {
                throw new IOException("SMTP server returned an incomplete response.");
            }
            try {
                responseCode = Integer.parseInt(line.substring(0, 3));
            } catch (NumberFormatException e) {
                throw new IOException("SMTP server returned an invalid response.", e);
            }
        } while (line.length() > 3 && line.charAt(3) == '-');

        for (int expected : expectedCodes) {
            if (responseCode == expected) {
                return;
            }
        }
        throw new IOException("SMTP request failed with response " + responseCode + ".");
    }
}
