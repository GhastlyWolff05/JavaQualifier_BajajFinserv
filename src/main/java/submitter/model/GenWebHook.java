package src.main.java.submitter.model;

public record GenerateWebhookReq(String name, String regNo, String email) {}

public record GenerateWebhookRes(String webhook, String accessToken) {}
