package com.f19.model.response

/**
 * Domain entity representing an uploaded file
 *
 * Contains the file's unique identifier and public URL
 */
data class UploadedFileDomainEntity(
    val id: String,
    val url: String
)

/**
 * Domain entity representing the response from uploadAvatar mutation
 *
 * This is the result of uploading an avatar image to the file service.
 * On success, contains the uploaded file's URL which can be used to update the user's profile.
 *
 * @property success Indicates whether the upload was successful
 * @property file The uploaded file information (null on failure)
 * @property error Error message (null on success)
 */
data class UploadAvatarResponseDomainEntity(
    val success: Boolean,
    val file: UploadedFileDomainEntity?,
    val error: String?
)
