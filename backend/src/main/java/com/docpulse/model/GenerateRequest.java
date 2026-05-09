package com.docpulse.model;

import jakarta.validation.constraints.Size;

public class GenerateRequest {

    @Size(max = 100)
    private String serviceName;

    @Size(max = 50)
    private String versionFrom;

    @Size(max = 50)
    private String versionTo;

    @Size(max = 20000)
    private String openApiText;

    @Size(max = 20000)
    private String commitMessages;

    public String getServiceName() { return serviceName; }
    public void setServiceName(String serviceName) { this.serviceName = serviceName; }

    public String getVersionFrom() { return versionFrom; }
    public void setVersionFrom(String versionFrom) { this.versionFrom = versionFrom; }

    public String getVersionTo() { return versionTo; }
    public void setVersionTo(String versionTo) { this.versionTo = versionTo; }

    public String getOpenApiText() { return openApiText; }
    public void setOpenApiText(String openApiText) { this.openApiText = openApiText; }

    public String getCommitMessages() { return commitMessages; }
    public void setCommitMessages(String commitMessages) { this.commitMessages = commitMessages; }
}
