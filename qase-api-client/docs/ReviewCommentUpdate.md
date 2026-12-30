

# ReviewCommentUpdate

At least one of `content` and `attachments` is required.

## Properties

| Name | Type | Description | Notes |
|------------ | ------------- | ------------- | -------------|
|**content** | **String** | Comment text in Markdown. Omit to leave the content unchanged. |  [optional] |
|**attachments** | **List&lt;String&gt;** | Hashes of files uploaded earlier to the same project with the attachment API (see &#x60;POST /attachment/{code}&#x60;). When provided, replaces the current attachment list; an empty array removes all attachments. Omit to leave attachments unchanged. |  [optional] |



