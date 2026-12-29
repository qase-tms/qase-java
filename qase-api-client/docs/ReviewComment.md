

# ReviewComment


## Properties

| Name | Type | Description | Notes |
|------------ | ------------- | ------------- | -------------|
|**hash** | **UUID** | Comment hash, unique identifier of the comment. |  [optional] |
|**content** | **String** | Comment text in Markdown. |  [optional] |
|**authorUuid** | **UUID** | Author UUID of the comment creator (see &#x60;GET /author&#x60;). |  [optional] |
|**attachments** | [**List&lt;AttachmentHash&gt;**](AttachmentHash.md) |  |  [optional] |
|**createdAt** | **OffsetDateTime** |  |  [optional] |
|**updatedAt** | **OffsetDateTime** |  |  [optional] |



