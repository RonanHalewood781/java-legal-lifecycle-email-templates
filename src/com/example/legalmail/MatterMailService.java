package com.example.legalmail;

import java.util.Map;

public final class MatterMailService {
    private final String templateNamespace;

    public MatterMailService(String templateNamespace) {
        this.templateNamespace = templateNamespace;
    }

    public LifecycleTemplate chooseTemplate(Matter matter) {
        if (matter.signedDocumentReady()) {
            return new LifecycleTemplate(templateNamespace + "-signed-document", "Your signed document is ready",
                    "<p>Hello {{clientName}}, your signed document is ready.</p><p><a href=\"{{actionUrl}}\">Download the signed document</a></p>");
        }
        if (matter.daysUntilDeadline() <= 7) {
            return new LifecycleTemplate(templateNamespace + "-deadline-follow-up", "Deadline follow-up for your matter",
                    "<p>Hello {{clientName}}, your matter deadline is in {{daysUntilDeadline}} days.</p><p><a href=\"{{actionUrl}}\">Review the matter</a></p>");
        }
        return new LifecycleTemplate(templateNamespace + "-matter-intake", "Matter intake received",
                "<p>Hello {{clientName}}, we received matter {{matterId}}.</p><p><a href=\"{{actionUrl}}\">Review intake</a></p>");
    }

    public Map<String, String> variables(Matter matter, String actionUrl) {
        return Map.of("matterId", matter.id(), "clientName", matter.clientName(),
                "daysUntilDeadline", Integer.toString(matter.daysUntilDeadline()), "actionUrl", actionUrl);
    }
}
