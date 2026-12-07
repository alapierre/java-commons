package pl.com.softproject.utils.xml;

import jakarta.xml.bind.JAXBElement;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import pl.com.softproject.utils.xml.fixture.ObjectFactory;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class BaseXMLSerializerTest {

    private final BaseXMLSerializer<JAXBElement<String>> serializer =
            new BaseXMLSerializer<>(ObjectFactory.class.getPackageName(), "value.xsd", "");

    @TempDir
    Path directory;

    @Test
    void readsAllInputTypes() throws IOException {
        String xml = "<value>42</value>";
        byte[] bytes = xml.getBytes(StandardCharsets.UTF_16);
        Path file = Files.write(directory.resolve("value.xml"), bytes);

        assertEquals("42", serializer.fromFile(file.toFile()).getValue());
        assertEquals("42", serializer.fromStream(new ByteArrayInputStream(bytes)).getValue());
        assertEquals("42", serializer.fromReader(new StringReader(xml)).getValue());
        assertEquals("42", serializer.fromString(xml).getValue());
    }

    @ParameterizedTest
    @ValueSource(booleans = {true, false})
    void customEntityIsUnavailableForAllInputTypes(boolean validate) throws IOException {
        String xml = "<!DOCTYPE value [<!ENTITY number '42'>]><value>&number;</value>";
        byte[] bytes = xml.getBytes(StandardCharsets.UTF_8);
        Path file = Files.write(directory.resolve("value.xml"), bytes);

        assertThrows(XMLParseException.class, () -> serializer.fromFile(file.toFile(), validate));
        assertThrows(XMLParseException.class, () -> serializer.fromStream(new ByteArrayInputStream(bytes), validate));
        assertThrows(XMLParseException.class, () -> serializer.fromReader(new StringReader(xml), validate));
        assertThrows(XMLParseException.class, () -> serializer.fromString(xml, validate));
    }

    @Test
    void schemaValidationIsOptional() {
        String xml = "<value>text</value>";
        assertThrows(XMLParseException.class, () -> serializer.fromString(xml));
        assertEquals("text", serializer.fromString(xml, false).getValue());
    }

    @Test
    void checksForTrailingMalformedXml() {
        assertThrows(XMLParseException.class, () -> serializer.fromString("<value>42</value><!-- end --><extra/>"));
    }
}
