package lk.suxnix.gym.config;

import org.glassfish.jersey.server.ResourceConfig;

public class AppConfig extends ResourceConfig {
    public AppConfig() {
        packages("lk.suxnix.gym.controller");
        packages("lk.suxnix.gym.middleware");
    }

}
