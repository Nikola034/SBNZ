package com.ftn.sbnz.service;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;

import org.kie.api.KieServices;
import org.kie.api.builder.KieBuilder;
import org.kie.api.builder.KieFileSystem;
import org.kie.api.builder.Message;
import org.kie.api.runtime.KieContainer;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class ServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(ServiceApplication.class, args);
    }

    /**
     * Programski kreiramo KieContainer od kmodule.xml i DRL fajlova ucitanih
     * iz classpath-a. Ovo je neophodno jer Drools-ov default mehanizam
     * (newKieContainer / getKieClasspathContainer) ne snalazi se sa Spring Boot
     * fat-jar layoutom (nested jars u BOOT-INF/lib).
     */
    @Bean
    public KieContainer kieContainer() {
        KieServices ks = KieServices.Factory.get();
        KieFileSystem kfs = ks.newKieFileSystem();

        String kmoduleXml =
            "<?xml version=\"1.0\" encoding=\"UTF-8\"?>" +
            "<kmodule xmlns=\"http://jboss.org/kie/6.0.0/kmodule\">" +
            "  <kbase name=\"mainKbase\" eventProcessingMode=\"stream\"" +
            "         packages=\"rules.forward,rules.cep,rules.backward\">" +
            "    <ksession name=\"mainKsession\" clockType=\"pseudo\" default=\"true\"/>" +
            "    <ksession name=\"mainKsessionRealtime\" clockType=\"realtime\"/>" +
            "  </kbase>" +
            "</kmodule>";
        kfs.writeKModuleXML(kmoduleXml);

        List<String> drls = List.of(
                "rules/forward/quality-rules.drl",
                "rules/forward/maintenance-rules.drl",
                "rules/forward/chain-rules.drl",
                "rules/cep/skart-cep.drl",
                "rules/backward/backward-rules.drl");
        for (String path : drls) {
            kfs.write("src/main/resources/" + path, readClasspath(path));
        }

        KieBuilder kb = ks.newKieBuilder(kfs).buildAll();
        if (kb.getResults().hasMessages(Message.Level.ERROR)) {
            StringBuilder sb = new StringBuilder("Drools build errors:\n");
            for (Message m : kb.getResults().getMessages(Message.Level.ERROR)) {
                sb.append("  ").append(m.getText()).append('\n');
            }
            throw new IllegalStateException(sb.toString());
        }

        return ks.newKieContainer(kb.getKieModule().getReleaseId());
    }

    private String readClasspath(String resourcePath) {
        try (InputStream in = getClass().getClassLoader().getResourceAsStream(resourcePath)) {
            if (in == null) {
                throw new IllegalStateException("Resurs nije na classpath-u: " + resourcePath);
            }
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new RuntimeException("Greska pri citanju " + resourcePath, e);
        }
    }
}
