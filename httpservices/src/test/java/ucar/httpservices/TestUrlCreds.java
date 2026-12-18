/*
 * Copyright (c) 2020-2026 University Corporation for Atmospheric Research/Unidata
 * See LICENSE for license information.
 */

package ucar.httpservices;

import static com.google.common.truth.Truth.assertThat;
import java.util.Arrays;
import java.util.Collection;
import org.apache.http.auth.AuthScope;
import org.apache.http.auth.Credentials;
import org.apache.http.client.CredentialsProvider;
import org.apache.http.impl.client.BasicCredentialsProvider;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

public class TestUrlCreds {

  private static final Logger logger = LoggerFactory.getLogger(TestUrlCreds.class);
  private String username;
  private String password;
  private String host;
  private int actualConnectionsBefore;

  // Each parameter should be placed as an argument here
  // Every time runner triggers, it will pass the arguments
  // from parameters we defined in primeNumbers() method



  public static Collection primeNumbers() {
    // {username, password, host}
    return Arrays.asList(new Object[][] {{"user", "someCoolFruitOrSomething", "my.server.edu"},
        {"user%40emailaddress.com", "someCoolerFruitOrSomething", "server.com"},});
  }

  @ParameterizedTest
  @MethodSource("primeNumbers")
  public void testUrlCred(String username, String password, String host) throws HTTPException {
    this.username = username;
    this.password = password;
    this.host = host;
    actualConnectionsBefore = HTTPSession.getActualConnections();
    String url = "https://" + username + ":" + password + "@" + host + "/something/garbage.grb?query";
    logger.debug("Testing {}", url);
    try (HTTPMethod method = HTTPFactory.Get(url)) {
      HTTPSession session = method.getSession();
      method.close();
      session.setCredentialsProvider(new BasicCredentialsProvider());
      try (HTTPMethod method2 = HTTPFactory.Get(session, url)) {
        HTTPSession session2 = method2.getSession();
        CredentialsProvider credentialsProvider = session2.sessionprovider;
        assertThat(credentialsProvider).isNotNull();
        AuthScope expectedAuthScope = new AuthScope(host, 80);
        Credentials credentials = credentialsProvider.getCredentials(expectedAuthScope);
        assertThat(credentials).isNotNull();
        assertThat(credentials.getUserPrincipal().getName()).isEqualTo(username);
        assertThat(credentials.getPassword()).isEqualTo(password);
      }
    }
  }

  @ParameterizedTest
  @MethodSource("primeNumbers")
  public void testUrlCredDefaultProvider(String username, String password, String host) throws HTTPException {
    this.username = username;
    this.password = password;
    this.host = host;
    actualConnectionsBefore = HTTPSession.getActualConnections();
    String url = "https://" + username + ":" + password + "@" + host + "/something/garbage.grb?query";
    logger.debug("Testing {}", url);
    try (HTTPMethod method = HTTPFactory.Get(url)) {
      // we should have a default BasicCredentialProvider available, even though
      // we didn't call the factory with a specific provider
      HTTPSession session = method.getSession();
      CredentialsProvider credentialsProvider = session.sessionprovider;
      assertThat(credentialsProvider).isNotNull();
      AuthScope expectedAuthScope = new AuthScope(host, 80);
      Credentials credentials = credentialsProvider.getCredentials(expectedAuthScope);
      assertThat(credentials).isNotNull();
      assertThat(credentials.getUserPrincipal().getName()).isEqualTo(username);
      assertThat(credentials.getPassword()).isEqualTo(password);
    }
  }

  @AfterEach
  public void checkAllConnectionsClosed() {
    assertThat(HTTPSession.getActualConnections()).isEqualTo(actualConnectionsBefore);
  }
}
