package com.example.legalmail;

import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class Demo {
    private static final Pattern ID = Pattern.compile("\"id\"\\s*:\\s*\"([^\"]+)\"");

    public static void main(String[] args) {
        Matter matter = new Matter("MAT-1042", "Jordan Lee", false, 4);
        MatterMailService service = new MatterMailService("legal-demo");
        LifecycleTemplate template = service.chooseTemplate(matter);
        System.out.println("selected template: " + template.name());
        if (Boolean.parseBoolean(System.getenv().getOrDefault("DEMO_SEND", "false"))) {
            String to = System.getenv("DEMO_EMAIL_TO");
            if (to == null || to.isBlank()) {
                throw new IllegalArgumentException("DEMO_EMAIL_TO is required when DEMO_SEND=true");
            }
            InfraiEmailClient client = new InfraiEmailClient();
            Map<String, String> variables = service.variables(matter, "https://example.test/matters/" + matter.id());
            String templateId = null;
            try {
                String created = client.createTemplate(template.name(), template.subject(), template.html(), variables);
                templateId = idFrom(created);
                client.updateTemplate(templateId, template.name(), template.subject(), template.html(), variables);
                String preview = client.previewTemplate(templateId, variables);
                System.out.println("preview response: " + preview);
                System.out.println("send response: " + client.send(to, templateId, variables));
            } finally {
                if (templateId != null) {
                    System.out.println("delete response: " + client.deleteTemplate(templateId));
                }
            }
        }
    }

    private static String idFrom(String response) {
        Matcher matcher = ID.matcher(response);
        if (!matcher.find()) throw new IllegalStateException("Template create response did not contain an id: " + response);
        return matcher.group(1);
    }
}
