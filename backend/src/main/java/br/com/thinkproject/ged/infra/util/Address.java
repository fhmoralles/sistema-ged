package br.com.thinkproject.ged.infra.util;

import br.com.thinkproject.ged.infra.persistence.converters.StringTrimConverter;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import javax.persistence.Column;
import javax.persistence.Convert;
import javax.persistence.Embeddable;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.validation.constraints.Digits;
import javax.validation.constraints.Size;
import org.hibernate.validator.constraints.Length;

@Embeddable
@JsonIgnoreProperties(ignoreUnknown = true)
public class Address {

    @Size(max = 8)
    @Digits(integer = 8, fraction = 0)
    @Column(name = "cep")
    @Convert(converter = StringTrimConverter.class)
    private String cep;

    //@Size(max = 200)
    @Column(name = "city")
    @Length(message = "Cidade deve ter no máximo 200 caracteres!", min = 0, max = 200)
    @Convert(converter = StringTrimConverter.class)
    private String city;

    @Column(name = "state")
    @Enumerated(EnumType.STRING)
    private UF state;

    //@Size(max = 200)
    @Column(name = "address")
    @Length(message = "Endereço deve ter no máximo 200 caracteres!", min = 0, max = 200)
    @Convert(converter = StringTrimConverter.class)
    private String address;

    //@Size(max = 10)
    @Column(name = "number")
    @Length(message = "Número deve ter no máximo 10 caracteres!", min = 0, max = 10)
    @Convert(converter = StringTrimConverter.class)
    private String number;

    //@Size(max = 200)
    @Column(name = "neighborhood")
    @Length(message = "Bairro deve ter no máximo 200 caracteres!", min = 0, max = 200)
    @Convert(converter = StringTrimConverter.class)
    private String neighborhood;

    //@Size(max = 200)
    @Column(name = "complement")
    @Length(message = "Complemento deve ter no máximo 200 caracteres!", min = 0, max = 200)
    @Convert(converter = StringTrimConverter.class)
    private String complement;

    @Deprecated
    public Address() {
        // Only for JPA
    }

    public String getFormattedAddress() {
        if (address == null) {
            return address;
        }

        if (number == null) {
            return String.format("%s - %s", address, neighborhood);
        }

        if (neighborhood == null) {
            return String.format("%s, %s", address, number);
        }

        return String.format("%s, %s - %s", address, number, neighborhood);
    }

    public String getFormattedCity() {
        if (city == null && state == null) {
            return null;
        }

        if (city == null) {
            return state.fullName;
        }

        if (state == null) {
            return city;
        }

        return String.format("%s (%s)", city, state.name());
    }

    public String getCep() {
        return cep;
    }

    public String getCity() {
        return city;
    }

    public UF getState() {
        return state;
    }

    public String getAddress() {
        return address;
    }

    public String getNumber() {
        return number;
    }

    public String getNeighborhood() {
        return neighborhood;
    }

    public String getComplement() {
        return complement;
    }
}
