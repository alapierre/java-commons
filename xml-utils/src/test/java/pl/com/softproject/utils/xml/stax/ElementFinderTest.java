package pl.com.softproject.utils.xml.stax;

import lombok.val;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import javax.xml.stream.XMLInputFactory;
import javax.xml.stream.XMLStreamException;
import java.io.File;
import java.io.IOException;
import java.io.StringReader;
import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * @author Adrian Lapierre {@literal al@alapierre.io}
 * Copyrights by original author 2021.12.27
 */
class ElementFinderTest {

    @Test
    void inputFactoryDisablesDtdAndExternalEntities() {
        XMLInputFactory factory = StaxFactories.newInputFactory();
        Assertions.assertEquals(false, factory.getProperty(XMLInputFactory.SUPPORT_DTD));
        Assertions.assertEquals(false, factory.getProperty(XMLInputFactory.IS_SUPPORTING_EXTERNAL_ENTITIES));
    }

    @Test
    void ignoresDtdDeclarationsForBothSearchModes() {
        String xml = "<!DOCTYPE root [<!ENTITY value '42'>]><root>&value;</root>";
        ElementFinder finder = new ElementFinder();
        Assertions.assertThrows(XMLStreamException.class, () -> finder.find(xml, "root"));
        Assertions.assertThrows(XMLStreamException.class, () -> finder.find(new StringReader(xml), Set.of("root")));
    }

    @Test
    void find() throws XMLStreamException, IOException {

        ElementFinder finder = new ElementFinder();

        val element = finder.find(
                new File("src/test/resources/Przyklad 1.xml"),
                "Faktura/Fa/P_2");

        val result = element.orElseThrow(IllegalStateException::new);

        Assertions.assertEquals("FV2022/02/150", result.getValue());
        Assertions.assertEquals("P_2", result.getName().getLocalPart());

    }

    @Test
    void FindElements() throws XMLStreamException, IOException {

        ElementFinder finder = new ElementFinder();

        val elements = new HashSet<String>();
        elements.add("Faktura/Fa/P_2");
        elements.add("Faktura/Podmiot1/DaneIdentyfikacyjne/NIP");

        val resp = finder.find(
                new File("src/test/resources/Przyklad 1.xml"),
                elements);

        resp.forEach(System.out::println);

        val map = resp.stream()
                .collect(Collectors.toMap(XmlElement::getPath, XmlElement::getValue));

        Assertions.assertEquals("FV2022/02/150", map.get("Faktura/Fa/P_2"));
        Assertions.assertEquals("9999999999", map.get("Faktura/Podmiot1/DaneIdentyfikacyjne/NIP"));

    }

}
