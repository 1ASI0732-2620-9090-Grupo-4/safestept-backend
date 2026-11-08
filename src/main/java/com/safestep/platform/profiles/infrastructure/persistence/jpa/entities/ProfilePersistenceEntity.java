package com.safestep.platform.profiles.infrastructure.persistence.jpa.entities;

import com.safestep.platform.profiles.infrastructure.persistence.jpa.converters.EmailAddressPersistenceConverter;
import com.safestep.platform.profiles.infrastructure.persistence.jpa.converters.EmailAddressValue;
import com.safestep.platform.profiles.infrastructure.persistence.jpa.embeddables.PersonNamePersistenceEmbeddable;
import com.safestep.platform.profiles.infrastructure.persistence.jpa.embeddables.StreetAddressPersistenceEmbeddable;
import com.safestep.platform.shared.infrastructure.persistence.jpa.entities.AuditableAbstractPersistenceEntity;
import jakarta.persistence.AttributeOverride;
import jakarta.persistence.AttributeOverrides;
import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

/** JPA entity that stores the profile data. */
@Entity
@Table(name = "profiles")
public class ProfilePersistenceEntity extends AuditableAbstractPersistenceEntity {

  @Embedded
  @AttributeOverrides({
    @AttributeOverride(name = "firstName", column = @Column(name = "first_name")),
    @AttributeOverride(name = "lastName", column = @Column(name = "last_name"))
  })
  private PersonNamePersistenceEmbeddable name;

  @Convert(converter = EmailAddressPersistenceConverter.class)
  @Column(name = "email_address", nullable = false, unique = true)
  private EmailAddressValue emailAddress;

  @Embedded
  @AttributeOverrides({
    @AttributeOverride(name = "street", column = @Column(name = "street_address_street")),
    @AttributeOverride(name = "number", column = @Column(name = "street_address_number")),
    @AttributeOverride(name = "city", column = @Column(name = "street_address_city")),
    @AttributeOverride(name = "postalCode", column = @Column(name = "street_address_postal_code")),
    @AttributeOverride(name = "country", column = @Column(name = "street_address_country"))
  })
  private StreetAddressPersistenceEmbeddable streetAddress;

  /** Creates an empty {@code ProfilePersistenceEntity} for use by the persistence framework. */
  public ProfilePersistenceEntity() {
    // Required by JPA: the persistence framework fills the fields through reflection.
  }

  public PersonNamePersistenceEmbeddable getName() {
    return name;
  }

  public void setName(PersonNamePersistenceEmbeddable name) {
    this.name = name;
  }

  public EmailAddressValue getEmailAddress() {
    return emailAddress;
  }

  public void setEmailAddress(EmailAddressValue emailAddress) {
    this.emailAddress = emailAddress;
  }

  public StreetAddressPersistenceEmbeddable getStreetAddress() {
    return streetAddress;
  }

  public void setStreetAddress(StreetAddressPersistenceEmbeddable streetAddress) {
    this.streetAddress = streetAddress;
  }
}
