package ru.avangard.problem3.config;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

@Component
public class PortArgumentHandler implements ApplicationRunner {

    @Override
    public void run(ApplicationArguments args) {
        if (args.containsOption("port")) {
            String port = args.getOptionValues("port").get(0);
            System.setProperty("PORT", port);
        }
    }
}