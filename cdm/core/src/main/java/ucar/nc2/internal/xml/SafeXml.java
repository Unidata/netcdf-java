/*
 * Copyright (c) 2026 University Corporation for Atmospheric Research/Unidata
 * See LICENSE for license information.
 */

package ucar.nc2.internal.xml;

import java.io.StringReader;
import org.jdom2.input.SAXBuilder;
import org.xml.sax.InputSource;

/**
 * Factory for XML parsers that are safe against XML External Entity (XXE) and entity expansion attacks.
 * <p>
 * All XML parsing in netCDF-Java should obtain its parser from here rather than calling {@code new SAXBuilder()}
 * directly. Documents containing a DOCTYPE declaration are rejected, and external entities / DTDs are never
 * resolved.
 */
public final class SafeXml {
  static final String DISALLOW_DOCTYPE = "http://apache.org/xml/features/disallow-doctype-decl";
  static final String EXTERNAL_GENERAL_ENTITIES = "http://xml.org/sax/features/external-general-entities";
  static final String EXTERNAL_PARAMETER_ENTITIES = "http://xml.org/sax/features/external-parameter-entities";
  static final String LOAD_EXTERNAL_DTD = "http://apache.org/xml/features/nonvalidating/load-external-dtd";

  private SafeXml() {}

  /**
   * Create a new, non-validating JDOM2 {@link SAXBuilder} hardened against XXE.
   * SAXBuilder is not thread-safe, so a new instance is returned on each call.
   *
   * @return a new hardened SAXBuilder
   */
  public static SAXBuilder newSAXBuilder() {
    SAXBuilder builder = new SAXBuilder();
    builder.setExpandEntities(false);
    builder.setFeature(DISALLOW_DOCTYPE, true);
    builder.setFeature(EXTERNAL_GENERAL_ENTITIES, false);
    builder.setFeature(EXTERNAL_PARAMETER_ENTITIES, false);
    builder.setFeature(LOAD_EXTERNAL_DTD, false);
    builder.setEntityResolver((publicId, systemId) -> new InputSource(new StringReader("")));
    return builder;
  }
}
