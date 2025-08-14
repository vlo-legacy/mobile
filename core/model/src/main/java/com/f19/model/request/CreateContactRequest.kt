package com.f19.model.request

data class CreateContactRequest(
    val contactId: String? = null,
    val primaryPhone: String? = null,
    val namePrefix: String? = null,
    val firstName: String? = null,
    val phoneticFirstName: String? = null,
    val middleName: String? = null,
    val phoneticMiddleName: String? = null,
    val lastName: String? = null,
    val phoneticLastName: String? = null,
    val nameSuffix: String? = null,
    val nickname: String? = null,
    val fileAs: String? = null,
    val company: String? = null,
    val department: String? = null,
    val title: String? = null,
    val birthday: String? = null,
    val nonGregorianBirthday: String? = null,
    val website: String? = null,
    val notes: String? = null,
    val photoData: PhotoData? = null,
    val labels: List<String>? = null,
    val phoneNumbers: List<PhoneNumber>? = null,
    val emails: List<Email>? = null,
    val addresses: List<Address>? = null,
    val relatedPersons: List<RelatedPerson>? = null,
    val relatedPersonsNumber: List<RelatedPersonNumber>? = null,
    val customFields: List<CustomField>? = null,
    val socialProfiles: List<SocialProfile>? = null,
    val instantMessages: List<InstantMessage>? = null,
    val dates: List<DateLabel>? = null,
    val blocked: Boolean? = null,
    val favorite: Boolean? = null,
    val organization: Boolean? = null,
)

//data class PhotoDataRequest(
//    val filename: String?,
//    val data: String?
//)
//
//data class PhoneNumberRequest(
//    val label: String?,
//    val number: String?
//)
//
//data class EmailRequest(
//    val label: String?,
//    val value: String?
//)
//
//data class AddressRequest(
//    val detail: String?,
//    val street: String?,
//    val city: String?,
//    val region: String?,
//    val postalCode: String?,
//    val country: String?
//)
//
//data class RelatedPersonRequest(
//    val label: String?,
//    val name: String?
//)
//
//data class RelatedPersonNumberRequest(
//    val label: String?,
//    val number: String?
//)
//
//data class CustomFieldRequest(
//    val field: String?,
//    val value: String?
//)
//
//data class SocialProfileRequest(
//    val service: String?,
//    val username: String?
//)
//
//data class InstantMessageRequest(
//    val service: String?,
//    val username: String?
//)
//
//data class DateLabelRequest(
//    val label: String?,
//    val date: String?
//)