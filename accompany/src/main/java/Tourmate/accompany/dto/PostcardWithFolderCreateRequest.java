package Tourmate.accompany.dto;

import lombok.Data;

@Data
public class PostcardWithFolderCreateRequest {
    private PostcardFolderCreateRequest folder;
    private PostcardCreateRequest postcard;
}
