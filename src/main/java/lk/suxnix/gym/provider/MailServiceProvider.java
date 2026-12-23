package lk.suxnix.gym.provider;

import jakarta.mail.Authenticator;
import jakarta.mail.PasswordAuthentication;
import lk.suxnix.gym.mail.Mailable;
import lk.suxnix.gym.util.Env;

import java.util.Properties;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

public class MailServiceProvider {
    private final ThreadPoolExecutor executor;
    private final Authenticator authenticator;
    private final BlockingQueue<Runnable> blockingQueue = new LinkedBlockingQueue<>();
    private final Properties properties = new Properties();
    private static MailServiceProvider mailServiceProvider;

    private MailServiceProvider() {
        // 1. Load SMTP Properties
        properties.put("mail.smtp.auth", "true");
        properties.put("mail.smtp.starttls.enable", "true");
        properties.put("mail.smtp.host", Env.get("mail.host"));
        properties.put("mail.smtp.port", Env.get("mail.port"));

        // 2. Initialize Authenticator immediately
        this.authenticator = new Authenticator() {
            @Override
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(
                        Env.get("mail.username"),
                        Env.get("mail.password")
                );
            }
        };

        // 3. Initialize Executor immediately to prevent NullPointerException
        this.executor = new ThreadPoolExecutor(
                2,
                5,
                5,
                TimeUnit.SECONDS,
                blockingQueue,
                new ThreadPoolExecutor.AbortPolicy()
        );
        this.executor.prestartCoreThread();
    }

    public static synchronized MailServiceProvider getInstance() {
        if (mailServiceProvider == null) {
            mailServiceProvider = new MailServiceProvider();
        }
        return mailServiceProvider;
    }

    /**
     * Optional: Re-initializes or logs status.
     * Since we moved logic to constructor, this is safer.
     */
    public void start() {
        if (executor == null || executor.isShutdown()) {
            mailServiceProvider = new MailServiceProvider();
        }
        System.out.println("\u001B[32mEmailServiceProvider is active and ready...\u001B[0m");
    }

    public void sendMail(Mailable mailable) {
        if (executor != null && !executor.isShutdown()) {
            executor.execute(mailable);
        } else {
            System.err.println("Mail Error: Executor is not initialized or shutdown!");
        }
    }

    public void shutdown() {
        if (executor != null) {
            executor.shutdown();
            try {
                if (!executor.awaitTermination(5, TimeUnit.SECONDS)) {
                    executor.shutdownNow();
                }
            } catch (InterruptedException e) {
                executor.shutdownNow();
            }
        }
    }

    public Properties getProperties() {
        return properties;
    }

    public Authenticator getAuthenticator() {
        return authenticator;
    }
}
