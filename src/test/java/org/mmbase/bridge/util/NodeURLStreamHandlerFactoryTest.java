/*

This software is OSI Certified Open Source Software.
OSI Certified is a certification mark of the Open Source Initiative.

The license (Mozilla version 1.0) can be read at the MMBase site.
See http://www.MMBase.org/license

*/
package org.mmbase.bridge.util;

import java.net.URL;
import org.mmbase.util.ResourceLoader;
import org.mmbase.util.xml.URIResolver;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Resources in the database have URL's like http://localhost/node/..., which ResourceLoader and URIResolver must not
 * consider remote. They don't use the network.
 */
public class NodeURLStreamHandlerFactoryTest {

    private static URL nodeURL(String name) {
        return new NodeURLStreamHandlerFactory.NodeURLStreamHandler(ResourceLoader.getConfigurationRoot(), 0).openConnection(name).getURL();
    }

    @Test
    public void nodeURLsAreNotRemote() throws Exception {
        URL node = nodeURL("caches.xml");
        assertEquals("http://localhost/node/caches.xml", node.toString());
        assertFalse(ResourceLoader.isRemote(node));
        // the same URL, but not made by ResourceLoader, would really use the network
        assertTrue(ResourceLoader.isRemote(new URL("http://localhost/node/caches.xml")));
    }

    @Test
    public void uriResolverAcceptsNodeURLs() throws Exception {
        URIResolver.EntryList extra = new URIResolver.EntryList();
        extra.add("db:", nodeURL("xslt/"));
        URIResolver r = new URIResolver(new java.io.File(System.getProperty("java.io.tmpdir")).toURI().toURL(), extra, false);
        URL u = r.resolveToURL("db:a.xsl", null);
        assertNotNull("node URL should not be refused", u);
        assertEquals("http://localhost/node/xslt/a.xsl", u.toString());
    }
}
