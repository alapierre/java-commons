package pl.com.softproject.utils.xml.fixture;

import jakarta.xml.bind.JAXBElement;
import jakarta.xml.bind.annotation.XmlElementDecl;
import jakarta.xml.bind.annotation.XmlRegistry;

import javax.xml.namespace.QName;

@XmlRegistry
public class ObjectFactory {

    @XmlElementDecl(name = "value")
    public JAXBElement<String> createValue(String value) {
        return new JAXBElement<>(new QName("value"), String.class, value);
    }
}
