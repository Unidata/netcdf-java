/*
 * Copyright (c) 2026 University Corporation for Atmospheric Research/Unidata
 * See LICENSE for license information.
 */

package ucar.nc2.internal.xml;

import static com.google.common.truth.Truth.assertThat;
import static org.junit.Assert.assertThrows;

import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.io.StringReader;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.atomic.AtomicInteger;
import org.jdom2.Document;
import org.jdom2.JDOMException;
import org.jdom2.input.SAXBuilder;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import thredds.client.catalog.Catalog;
import thredds.client.catalog.builder.CatalogBuilder;
import ucar.nc2.internal.ncml.NcmlReader;

/** Tests that XML parsing is hardened against XML External Entity (XXE) attacks. */
public class TestSafeXml {

  private static final String NCML_NS = "http://www.unidata.ucar.edu/namespaces/netcdf/ncml-2.2";
  private static final String CATALOG_NS = "http://www.unidata.ucar.edu/namespaces/thredds/InvCatalog/v1.0";

  private HttpServer server;
  private final AtomicInteger hits = new AtomicInteger();
  private String dtdUrl;

  @Before
  public void startServer() throws IOException {
    server = HttpServer.create(new InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0);
    server.createContext("/", exchange -> {
      hits.incrementAndGet();
      byte[] body = "<!ENTITY pwned \"pwned\">".getBytes(StandardCharsets.UTF_8);
      exchange.sendResponseHeaders(200, body.length);
      exchange.getResponseBody().write(body);
      exchange.close();
    });
    server.start();
    dtdUrl = "http://" + server.getAddress().getHostString() + ":" + server.getAddress().getPort() + "/evil.dtd";
  }

  @After
  public void stopServer() {
    server.stop(0);
  }

  private String xxe(String rootElement, String ns) {
    return "<?xml version=\"1.0\"?>\n" + "<!DOCTYPE " + rootElement + " [ <!ENTITY % ext SYSTEM \"" + dtdUrl
        + "\"> %ext; ]>\n" + "<" + rootElement + " xmlns=\"" + ns + "\"/>";
  }

  @Test
  public void unhardenedBuilderFetchesExternalParameterEntity() throws Exception {
    SAXBuilder unsafe = new SAXBuilder();
    unsafe.setExpandEntities(false);
    unsafe.build(new StringReader(xxe("netcdf", NCML_NS)));
    assertThat(hits.get()).isGreaterThan(0);
  }

  @Test
  public void rejectsExternalParameterEntity() {
    JDOMException e = assertThrows(JDOMException.class,
        () -> SafeXml.newSAXBuilder().build(new StringReader(xxe("netcdf", NCML_NS))));
    assertThat(e.getMessage()).contains("DOCTYPE");
    assertThat(hits.get()).isEqualTo(0);
  }

  @Test
  public void rejectsExternalDtd() {
    String xml = "<?xml version=\"1.0\"?>\n<!DOCTYPE netcdf SYSTEM \"" + dtdUrl + "\">\n<netcdf/>";
    assertThrows(JDOMException.class, () -> SafeXml.newSAXBuilder().build(new StringReader(xml)));
    assertThat(hits.get()).isEqualTo(0);
  }

  @Test
  public void rejectsInternalEntityExpansion() {
    String xml = "<?xml version=\"1.0\"?>\n<!DOCTYPE lolz [\n" + " <!ENTITY lol \"lol\">\n"
        + " <!ENTITY lol1 \"&lol;&lol;&lol;&lol;&lol;&lol;&lol;&lol;&lol;&lol;\">\n"
        + " <!ENTITY lol2 \"&lol1;&lol1;&lol1;&lol1;&lol1;&lol1;&lol1;&lol1;&lol1;&lol1;\">\n"
        + " <!ENTITY lol3 \"&lol2;&lol2;&lol2;&lol2;&lol2;&lol2;&lol2;&lol2;&lol2;&lol2;\">\n"
        + "]>\n<lolz>&lol3;</lolz>";
    JDOMException e = assertThrows(JDOMException.class, () -> SafeXml.newSAXBuilder().build(new StringReader(xml)));
    assertThat(e.getMessage()).contains("DOCTYPE");
  }

  @Test
  public void parsesOrdinaryDocument() throws Exception {
    String xml = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n<netcdf xmlns=\"" + NCML_NS + "\">\n"
        + "  <attribute name=\"title\" value=\"ok &amp; fine\"/>\n</netcdf>";
    Document doc = SafeXml.newSAXBuilder().build(new StringReader(xml));
    assertThat(doc.getRootElement().getName()).isEqualTo("netcdf");
    assertThat(doc.getRootElement().getChildren().get(0).getAttributeValue("value")).isEqualTo("ok & fine");
  }

  @Test
  public void returnsNewInstanceEachCall() {
    assertThat(SafeXml.newSAXBuilder()).isNotSameInstanceAs(SafeXml.newSAXBuilder());
  }

  @Test
  public void ncmlReaderRejectsXxe() {
    assertThrows(IOException.class,
        () -> NcmlReader.readNcml(new StringReader(xxe("netcdf", NCML_NS)), "test.ncml", null));
    assertThat(hits.get()).isEqualTo(0);
  }

  @Test
  public void catalogBuilderRejectsXxe() {
    CatalogBuilder builder = new CatalogBuilder();
    Catalog cat = builder.buildFromString(xxe("catalog", CATALOG_NS), URI.create("http://localhost/catalog.xml"));
    assertThat(builder.hasFatalError()).isTrue();
    assertThat(cat).isNull();
    assertThat(hits.get()).isEqualTo(0);
  }
}
