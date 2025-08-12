package com.f19.model.request

import com.google.gson.annotations.SerializedName

data class SyncContactsRequest(
    @SerializedName("contacts")
    val contacts: List<ContactSyncData>
)

data class ContactSyncData(
    @SerializedName("contactId")
    val contactId: String? = null,
    @SerializedName("primaryPhone")
    val primaryPhone: String? = null,
    @SerializedName("namePrefix")
    val namePrefix: String? = null,
    @SerializedName("firstName")
    val firstName: String? = null,
    @SerializedName("phoneticFirstName")
    val phoneticFirstName: String? = null,
    @SerializedName("middleName")
    val middleName: String? = null,
    @SerializedName("phoneticMiddleName")
    val phoneticMiddleName: String? = null,
    @SerializedName("lastName")
    val lastName: String? = null,
    @SerializedName("phoneticLastName")
    val phoneticLastName: String? = null,
    @SerializedName("nameSuffix")
    val nameSuffix: String? = null,
    @SerializedName("nickname")
    val nickname: String? = null,
    @SerializedName("fileAs")
    val fileAs: String? = null,
    @SerializedName("givenName")
    val givenName: String? = null,
    @SerializedName("company")
    val company: String? = null,
    @SerializedName("department")
    val department: String? = null,
    @SerializedName("title")
    val title: String? = null,
    @SerializedName("birthday")
    val birthday: String? = null,
    @SerializedName("nonGregorianBirthday")
    val nonGregorianBirthday: String? = null,
    @SerializedName("website")
    val website: String? = null,
    @SerializedName("notes")
    val notes: String? = null,
    @SerializedName("photoData")
    val photoData: PhotoData? = null,
    @SerializedName("labels")
    val labels: List<String>? = null,
    @SerializedName("phoneNumbers")
    val phoneNumbers: List<PhoneNumber>? = null,
    @SerializedName("emails")
    val emails: List<Email>? = null,
    @SerializedName("addresses")
    val addresses: List<Address>? = null,
    @SerializedName("relatedPersons")
    val relatedPersons: List<RelatedPerson>? = null,
    @SerializedName("relatedPersonsNumber")
    val relatedPersonsNumber: List<RelatedPersonNumber>? = null,
    @SerializedName("customFields")
    val customFields: List<CustomField>? = null,
    @SerializedName("socialProfiles")
    val socialProfiles: List<SocialProfile>? = null,
    @SerializedName("instantMessages")
    val instantMessages: List<InstantMessage>? = null,
    @SerializedName("dates")
    val dates: List<DateLabel>? = null,
    @SerializedName("blocked")
    val blocked: Boolean? = null,
    @SerializedName("favorite")
    val favorite: Boolean? = null,
    @SerializedName("organization")
    val organization: Boolean? = null
)

data class PhotoData(
    @SerializedName("filename")
    val filename: String,
    @SerializedName("data")
    val data: String
)

data class PhoneNumber(
    @SerializedName("label")
    val label: String,
    @SerializedName("number")
    val number: String
)

data class Email(
    @SerializedName("label")
    val label: String,
    @SerializedName("value")
    val value: String
)

data class Address(
    @SerializedName("detail")
    val detail: String? = null,
    @SerializedName("street")
    val street: String? = null,
    @SerializedName("city")
    val city: String? = null,
    @SerializedName("region")
    val region: String? = null,
    @SerializedName("postalCode")
    val postalCode: String? = null,
    @SerializedName("country")
    val country: String? = null
)

data class RelatedPerson(
    @SerializedName("label")
    val label: String,
    @SerializedName("name")
    val name: String
)

data class RelatedPersonNumber(
    @SerializedName("label")
    val label: String,
    @SerializedName("number")
    val number: String
)

data class CustomField(
    @SerializedName("field")
    val field: String,
    @SerializedName("value")
    val value: String
)

data class SocialProfile(
    @SerializedName("service")
    val service: String,
    @SerializedName("username")
    val username: String
)

data class InstantMessage(
    @SerializedName("service")
    val service: String,
    @SerializedName("username")
    val username: String
)

data class DateLabel(
    @SerializedName("label")
    val label: String,
    @SerializedName("date")
    val date: String
)
