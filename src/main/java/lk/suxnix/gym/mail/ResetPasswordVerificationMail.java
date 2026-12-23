package lk.suxnix.gym.mail;

import io.rocketbase.mail.model.HtmlTextEmail;
import jakarta.mail.Message;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.InternetAddress;
import lk.suxnix.gym.util.Env;

public class ResetPasswordVerificationMail extends Mailable {
    private final String to;

    public ResetPasswordVerificationMail(String to) {
        this.to = to;
    }

    @Override
    public void build(Message message) throws MessagingException {
        message.setRecipient(Message.RecipientType.TO, new InternetAddress(to));
        message.setSubject("Reset Password - " + Env.get("app.name"));

        String appURL = Env.get("app.url");
        String appName = Env.get("app.name");
        String verifyURL = appURL + "/add-new-password.html?email=" + to;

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
                + "    .title { font-size: 22px; font-weight: 700; margin-bottom: 12px; color: #111111; }"
                + "    .subtitle { font-size: 14px; color: #666666; margin-bottom: 25px; line-height: 1.5; }"
                + "    .btn { display: inline-block; background-color: #ff5e14; color: #ffffff !important; padding: 14px 32px; border-radius: 6px; text-decoration: none; font-weight: bold; font-size: 15px; margin: 15px 0 25px 0; box-shadow: 0 4px 10px rgba(255,94,20,0.3); }"
                + "    .note { font-size: 13px; color: #777777; background: #f8f9fa; padding: 12px; border-radius: 6px; margin-bottom: 20px; text-align: center; border-left: 4px solid #ff5e14; }"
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
                + "      <div class=\"title\">Reset Your Password</div>"
                + "      <div class=\"subtitle\">We received a request to reset your password for " + appName + ". Click the button below to choose a new password.</div>"
                + "      "
                + "      <a href=\"" + verifyURL + "\" class=\"btn\">Reset Password</a>"
                + "      "
                + "      <div class=\"note\">"
                + "        If you didn't request a password reset, you can safely ignore this email. Your password will remain unchanged."
                + "      </div>"
                + "      "
                + "      <div class=\"link-text\">"
                + "        If you have any trouble clicking the button, copy and paste this link into your browser:<br>"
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
