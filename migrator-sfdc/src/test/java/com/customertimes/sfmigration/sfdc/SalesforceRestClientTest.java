package com.customertimes.sfmigration.sfdc;

import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.equalTo;
import static com.github.tomakehurst.wiremock.client.WireMock.get;
import static com.github.tomakehurst.wiremock.client.WireMock.urlEqualTo;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import com.customertimes.sfmigration.core.org.AccessToken;
import com.customertimes.sfmigration.core.org.InstanceUrl;
import com.customertimes.sfmigration.core.org.OrgRef;
import com.customertimes.sfmigration.core.port.AuthPort;
import com.customertimes.sfmigration.core.port.SObjectClient.SObjectSummary;
import com.customertimes.sfmigration.core.schema.SObjectDescriptor;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.tomakehurst.wiremock.WireMockServer;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.web.client.RestClient;

class SalesforceRestClientTest {

    private WireMockServer wireMock;
    private SalesforceRestClient client;
    private final AuthPort auth = Mockito.mock(AuthPort.class);

    @BeforeEach
    void start() {
        wireMock = new WireMockServer(0);
        wireMock.start();
        AccessToken token =
                new AccessToken(
                        "fake-token",
                        InstanceUrl.of(wireMock.baseUrl()),
                        Instant.now().plusSeconds(3600));
        when(auth.tokenFor(any())).thenReturn(token);
        client = new SalesforceRestClient(auth, RestClient.builder(), new ObjectMapper());
    }

    @AfterEach
    void stop() {
        wireMock.stop();
    }

    @Test
    void describe_global_returns_summary_list() {
        wireMock.stubFor(
                get(urlEqualTo("/services/data/v60.0/sobjects"))
                        .withHeader("Authorization", equalTo("Bearer fake-token"))
                        .willReturn(
                                aResponse()
                                        .withHeader("Content-Type", "application/json")
                                        .withBody(
                                                "{\"sobjects\":["
                                                    + "{\"name\":\"Account\",\"label\":\"Account\","
                                                    + "\"queryable\":true,\"custom\":false},"
                                                    + "{\"name\":\"My__c\",\"label\":\"My\","
                                                    + "\"queryable\":true,\"custom\":true}]}")));

        List<SObjectSummary> result = client.describeGlobal(OrgRef.of("source"));
        assertThat(result).extracting(SObjectSummary::name).containsExactly("Account", "My__c");
    }

    @Test
    void describe_sobject_parses_field_metadata() {
        wireMock.stubFor(
                get(urlEqualTo("/services/data/v60.0/sobjects/Account/describe"))
                        .willReturn(
                                aResponse()
                                        .withHeader("Content-Type", "application/json")
                                        .withBody(
                                                "{\"name\":\"Account\",\"label\":\"Account\","
                                                    + "\"queryable\":true,\"createable\":true,"
                                                    + "\"updateable\":true,\"customSetting\":false,\"fields\":["
                                                    + "  {\"name\":\"Id\",\"type\":\"id\",\"createable\":false,"
                                                    + "   \"updateable\":false,\"nillable\":false,\"calculated\":false,"
                                                    + "   \"externalId\":false,\"unique\":true,\"referenceTo\":[]},"
                                                    + "  {\"name\":\"ParentId\",\"type\":\"reference\",\"createable\":true,"
                                                    + "   \"updateable\":true,\"nillable\":true,\"calculated\":false,"
                                                    + "   \"externalId\":false,\"unique\":false,\"referenceTo\":[\"Account\"]}"
                                                    + "]}")));

        SObjectDescriptor descriptor = client.describeSObject(OrgRef.of("source"), "Account");
        assertThat(descriptor.name()).isEqualTo("Account");
        assertThat(descriptor.fields()).hasSize(2);
        assertThat(descriptor.fields().get(1).referenceTo()).containsExactly("Account");
    }
}
