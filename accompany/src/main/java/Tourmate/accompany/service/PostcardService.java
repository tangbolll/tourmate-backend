package Tourmate.accompany.service;

import Tourmate.accompany.domain.MyTour;
import Tourmate.accompany.domain.Postcard;
import Tourmate.accompany.domain.PostcardFolder;
import Tourmate.accompany.domain.User;
import Tourmate.accompany.dto.PostcardCreateRequest;
import Tourmate.accompany.dto.PostcardFolderCreateRequest;
import Tourmate.accompany.dto.PostcardFolderResponse;
import Tourmate.accompany.dto.PostcardFolderUpdateRequest;
import Tourmate.accompany.dto.PostcardResponse;
import Tourmate.accompany.dto.PostcardSimpleResponse;
import Tourmate.accompany.dto.PostcardUpdateRequest;
import Tourmate.accompany.repository.MyTourRepository;
import Tourmate.accompany.repository.PostcardFolderRepository;
import Tourmate.accompany.repository.PostcardRepository;
import Tourmate.accompany.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class PostcardService {

    private final PostcardRepository postcardRepository;
    private final PostcardFolderRepository postcardFolderRepository;
    private final UserRepository userRepository;

    // 엽서 생성(기존 폴더에 추가)
    @Transactional
    public PostcardResponse createPostcardInExistingFolder(String userEmail, Long folderId, PostcardCreateRequest request) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new IllegalArgumentException("해당 유저가 없습니다."));

        PostcardFolder folder = postcardFolderRepository.findById(folderId)
                .orElseThrow(() -> new IllegalArgumentException("해당 폴더가 없습니다."));

        Postcard postcard = Postcard.createPostcard(user, folder, request.getContent(), request.getImageUrl(), request.getPostcardType());
        postcardRepository.save(postcard);


        return new PostcardResponse(postcard);
    }

    public Page<PostcardSimpleResponse> getPostcardFeed(Pageable pageable) {
        Page<Postcard> postcards = postcardRepository.findAllByOrderByCreatedAtDesc(pageable);
        return postcards.map(PostcardSimpleResponse::new);
    }

    // 엽서 생성(새 폴더에 추가), 엽서 폴더 생성
    @Transactional
    public PostcardResponse createPostcardWithNewFolder(String userEmail, PostcardFolderCreateRequest folderRequest, PostcardCreateRequest postcardRequest) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new IllegalArgumentException("해당 유저가 없습니다."));

        PostcardFolder newFolder = PostcardFolder.createPostcardFolder(user, folderRequest.getTitle(), folderRequest.getStartDate(), folderRequest.getEndDate());
        postcardFolderRepository.save(newFolder);

        Postcard postcard = Postcard.createPostcard(user, newFolder, postcardRequest.getContent(), postcardRequest.getImageUrl(), postcardRequest.getPostcardType());
        postcardRepository.save(postcard);

        return new PostcardResponse(postcard);
    }

    // 엽서 불러오기 (ID로)
    @Transactional
    public PostcardResponse getPostcard(Long postcardId) {
        Postcard postcard = postcardRepository.findById(postcardId).orElseThrow(() -> new IllegalArgumentException("해당 엽서가 없습니다."));
        return new PostcardResponse(postcard);
    }

    // 엽서 불러오기 (폴더로)
    @Transactional
    public List<PostcardSimpleResponse> getPostcardsByFolder(Long folderId) {
        PostcardFolder folder = postcardFolderRepository.findById(folderId)
                .orElseThrow(() -> new IllegalArgumentException("해당 폴더가 없습니다."));

        List<Postcard> postcards = folder.getPostcards();

        return postcards.stream()
                .map(PostcardSimpleResponse::new)
                .collect(Collectors.toList());
    }
    // 엽서 수정
    @Transactional
    public PostcardResponse updatePostcard(Long postcardId, PostcardUpdateRequest request) {
        Postcard postcard = postcardRepository.findById(postcardId).orElseThrow(() -> new IllegalArgumentException("해당 엽서가 없습니다."));
        postcard.updatePostcard(request.getTitle(), request.getStartDate(), request.getEndDate(), request.getContent(), request.getImageUrl(), request.getPostcardType());
        return new PostcardResponse(postcard);
    }

    // 엽서 공개범위 수정
    @Transactional
    public void toggleFavorite(Long postcardId) {
        Postcard postcard = postcardRepository.findById(postcardId)
                .orElseThrow(() -> new IllegalArgumentException("해당 엽서를 찾을 수 없습니다."));

        postcard.toggleFavorite(); // 즐겨찾기 상태 변경
    }

    // 엽서 삭제
    @Transactional
    public void deletePostcard(Long postcardId) {
        Postcard postcard = postcardRepository.findById(postcardId).orElseThrow(() -> new IllegalArgumentException("해당 엽서가 없습니다."));
        postcardRepository.delete(postcard);
    }

    // 엽서보드 조회
    @Transactional(readOnly = true)
    public List<PostcardSimpleResponse> getFavoritePostcards(String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new IllegalArgumentException("해당 유저가 없습니다."));

        List<Postcard> favoritePostcards = postcardRepository.findByUserAndIsFavoriteTrue(user);

        return favoritePostcards.stream()
                .map(PostcardSimpleResponse::new)
                .collect(Collectors.toList());
    }

    // 폴더목록 조회
    @Transactional(readOnly = true)
    public List<PostcardFolderResponse> getFoldersByUser(String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new IllegalArgumentException("유저 없음"));

        List<PostcardFolder> folders = postcardFolderRepository.findByUser(user);
        return folders.stream()
                .map(PostcardFolderResponse::new)
                .collect(Collectors.toList());
    }

    // 엽서 폴더 수정
    @Transactional
    public void updateFolder(Long folderId, PostcardFolderUpdateRequest request) {
        PostcardFolder folder = postcardFolderRepository.findById(folderId)
                .orElseThrow(() -> new IllegalArgumentException("폴더 없음"));

        folder.updatePostcardFolder(request.getTitle(), request.getStartDate(), request.getEndDate());
    }

    // 엽서 폴더 삭제
    @Transactional
    public void deleteFolder(Long folderId) {
        PostcardFolder folder = postcardFolderRepository.findById(folderId)
                .orElseThrow(() -> new IllegalArgumentException("폴더 없음"));

        postcardFolderRepository.delete(folder);
    }


    @Transactional
    public void reportPostcard(Long postcardId, String reason) {
        Postcard postcard = postcardRepository.findById(postcardId)
                .orElseThrow(() -> new IllegalArgumentException("해당 엽서가 없습니다."));
        // 실제 신고 처리 로직 (예: 신고 테이블에 저장, 관리자에게 알림 등)
        System.out.println("엽서 신고 접수: Postcard ID = " + postcardId + ", Reason = " + reason);
        // TODO: 신고 내용을 데이터베이스에 저장하거나 관리자에게 알림을 보내는 로직 추가
    }
}
