package com.agripredict.farmer.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class MlServiceProperties {

    @Value("${agripredict.ml.service-url:http://localhost:8000}")
    private String serviceUrl;

    @Value("${agripredict.ml.timeout-seconds:30}")
    private int timeoutSeconds;

    @Value("${agripredict.ml.connect-timeout-seconds:10}")
    private int connectTimeoutSeconds;

    public String getServiceUrl() {
        return serviceUrl;
    }

    public void setServiceUrl(String serviceUrl) {
        this.serviceUrl = serviceUrl;
    }

    public int getTimeoutSeconds() {
        return timeoutSeconds;
    }

    public void setTimeoutSeconds(int timeoutSeconds) {
        this.timeoutSeconds = timeoutSeconds;
    }

    public int getConnectTimeoutSeconds() {
        return connectTimeoutSeconds;
    }

    public void setConnectTimeoutSeconds(int connectTimeoutSeconds) {
        this.connectTimeoutSeconds = connectTimeoutSeconds;
    }
}
