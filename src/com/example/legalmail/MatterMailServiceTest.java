package com.example.legalmail;

public final class MatterMailServiceTest {
    public static void main(String[] args) {
        Matter signedAndNearDeadline = new Matter("MAT-7", "Avery Chen", true, 2);
        LifecycleTemplate chosen = new MatterMailService("test").chooseTemplate(signedAndNearDeadline);
        if (!chosen.name().equals("test-signed-document")) {
            throw new AssertionError("signed document must take priority over deadline follow-up");
        }
        System.out.println("business decision passed: signed document priority");
    }
}
