package lk.suxnix.gym.mail;

import io.rocketbase.mail.model.HtmlTextEmail;
import jakarta.mail.Message;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.InternetAddress;
import lk.suxnix.gym.util.Env;

public class VerificationMail extends Mailable {

    private final String to;
    private final String verificationCode;

    public VerificationMail(String to, String verificationCode) {
        this.to = to;
        this.verificationCode = verificationCode;
    }

    @Override
    public void build(Message message) throws MessagingException {
        message.setRecipient(Message.RecipientType.TO, new InternetAddress(to));
        message.setSubject("Email Verification Code - " + Env.get("app.name"));

        String appURL = Env.get("app.url");
        String appName = Env.get("app.name");
        String verifyURL = appURL + "/verify-account.html?email=" + to + "&verificationCode=" + verificationCode;

        String htmlContent = "<!DOCTYPE html>"
                + "<html>"
                + "<head>"
                + "  <meta charset=\"utf-8\">"
                + "  <meta name=\"viewport\" content=\"width=device-width, initial-scale=1.0\">"
                + "  <style>"
                + "    body { font-family: 'Segoe UI', Helvetica, Arial, sans-serif; background-color: #f4f6f8; margin: 0; padding: 20px; }"
                + "    .container { max-width: 550px; margin: 20px auto; background: #ffffff; border-radius: 12px; overflow: hidden; box-shadow: 0 4px 15px rgba(0,0,0,0.08); }"
                + "    .header { background: #000000; padding: 25px; text-align: center; }"
                + "    .header img { height: 40px; }"
                + "    .content { padding: 35px 30px; text-align: center; color: #333333; }"
                + "    .title { font-size: 22px; font-weight: 700; margin-bottom: 10px; color: #111111; }"
                + "    .subtitle { font-size: 14px; color: #666666; margin-bottom: 25px; line-height: 1.5; }"
                + "    .code-box { background: #fff5f0; border: 2px dashed #ff5e14; border-radius: 8px; padding: 15px; margin: 20px 0; display: inline-block; width: 80%; }"
                + "    .code-title { font-size: 12px; color: #777777; text-transform: uppercase; letter-spacing: 1px; margin-bottom: 5px; font-weight: 600; }"
                + "    .code { font-size: 32px; font-weight: 800; color: #ff5e14; letter-spacing: 6px; font-family: monospace; }"
                + "    .btn { display: inline-block; background-color: #ff5e14; color: #ffffff !important; padding: 14px 32px; border-radius: 6px; text-decoration: none; font-weight: bold; font-size: 15px; margin: 15px 0; box-shadow: 0 4px 10px rgba(255,94,20,0.3); }"
                + "    .footer { background: #f8f9fa; padding: 20px; text-align: center; font-size: 12px; color: #888888; border-top: 1px solid #eeeeee; }"
                + "    .link-text { font-size: 12px; color: #888888; word-break: break-all; margin-top: 20px; line-height: 1.4; }"
                + "    .link-text a { color: #ff5e14; text-decoration: underline; }"
                + "  </style>"
                + "</head>"
                + "<body>"
                + "  <div class=\"container\">"
                + "    <div class=\"header\">"
                + "      <img src=\"https://aetheroxskills.com/wp-content/themes/suxnix/assets/img/logo/logo.png\" alt=\"Logo\">"
                + "    </div>"
                + "    <div class=\"content\">"
                + "      <div class=\"title\">Welcome to " + appName + "!</div>"
                + "      <div class=\"subtitle\">Thanks for registering. Please verify your email address to get started.</div>"
                + "      "
                + "      <div class=\"code-box\">"
                + "        <div class=\"code-title\">Your Verification Code</div>"
                + "        <div class=\"code\">" + verificationCode + "</div>"
                + "      </div>"
                + "      <br>"
                + "      <a href=\"" + verifyURL + "\" class=\"btn\">Verify Account</a>"
                + "      "
                + "      <div class=\"link-text\">"
                + "        If the button above doesn't work, copy and paste this link into your browser:<br>"
                + "        <a href=\"" + verifyURL + "\">" + verifyURL + "</a>"
                + "      </div>"
                + "    </div>"
                + "    <div class=\"footer\">"
                + "      &copy; " + appName + ". All Rights Reserved.<br>"
                + "      <a href=\"" + appURL + "\" style=\"color: #888888;\">" + appURL + "</a>"
                + "    </div>"
                + "  </div>"
                + "</body>"
                + "</html>";

        message.setContent(htmlContent, "text/html; charset=utf-8");
    }
}

