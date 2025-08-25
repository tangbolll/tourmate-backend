package Tourmate.accompany.service;

import Tourmate.accompany.domain.User;
import Tourmate.accompany.jwt.JwtTokenProvider;
import Tourmate.accompany.repository.UserRepository;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.reactive.function.BodyInserters;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

@Service
@RequiredArgsConstructor
@Transactional
public class KakaoService {

    private static final Logger log = LoggerFactory.getLogger(KakaoService.class);

    private final UserRepository userRepository;
    private final JwtTokenProvider jwtTokenProvider;
    private final WebClient webClient;

    @Value("${kakao.client.id}")
    private String clientId;

    @Value("${kakao.redirect.uri}")
    private String redirectUri;

    @Value("${kakao.client.secret}")
    private String clientSecret;

    @Value("${kakao.provider.token-uri}")
    private String tokenUri;

    @Value("${kakao.provider.user-info-uri}")
    private String userInfoUri;

    public String processKakaoLogin(String code) {
        log.info("Processing Kakao login with code: {}", code);
        String accessToken = getAccessToken(code);
        KakaoUserInfo userInfo = getUserInfo(accessToken);

        User user = userRepository.findByKakaoId(userInfo.getId())
                .orElseGet(() -> userRepository.save(new User(
                        userInfo.getId(),
                        userInfo.getNickname(),
                        null, // Pass null for email
                        userInfo.getProfileImageUrl()
                )));

        return jwtTokenProvider.createToken(user.getKakaoId().toString());
    }

    private String getAccessToken(String code) {
        log.info("Attempting to get access token from Kakao token URI: {}", tokenUri);
        log.info("Request parameters: grant_type=authorization_code, client_id={}, redirect_uri={}, code={}, client_secret={}",
                 clientId, redirectUri, code, clientSecret);

        String response;
        try {
            response = webClient.post()
                    .uri(tokenUri)
                    .header(HttpHeaders.CONTENT_TYPE, "application/x-www-form-urlencoded;charset=utf-8")
                    .body(BodyInserters.fromFormData("grant_type", "authorization_code")
                            .with("client_id", clientId)
                            .with("redirect_uri", redirectUri)
                            .with("code", code)
                            .with("client_secret", clientSecret))
                    .retrieve()
                    .bodyToMono(String.class)
                    .block();
            log.info("Received response from Kakao token endpoint: {}", response);
        } catch (WebClientResponseException e) {
            log.error("Error response from Kakao token endpoint: Status={}, Body={}", e.getStatusCode(), e.getResponseBodyAsString(), e);
            throw e; // Re-throw the exception so it propagates
        }

        JSONObject jsonObject = new JSONObject(response);
        return jsonObject.getString("access_token");
    }

    private KakaoUserInfo getUserInfo(String accessToken) {
        String response = webClient.get()
                .uri(userInfoUri)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + accessToken)
                .header(HttpHeaders.CONTENT_TYPE, "application/x-www-form-urlencoded;charset=utf-8")
                .retrieve()
                .bodyToMono(String.class)
                .block();

        JSONObject jsonObject = new JSONObject(response);
        JSONObject properties = jsonObject.getJSONObject("properties");
        JSONObject kakaoAccount = jsonObject.getJSONObject("kakao_account");

        Long id = jsonObject.getLong("id");
        String nickname = properties.getString("nickname");
        String profileImage = properties.has("profile_image") ? properties.getString("profile_image") : null;
        // String email = kakaoAccount.has("email") ? kakaoAccount.getString("email") : null; // Commented out
        String email = null; // Set email to null

        return new KakaoUserInfo(id, nickname, profileImage);
    }

    @Getter
    private static class KakaoUserInfo {
        private final Long id;
        private final String nickname;
        // private final String email;
        private final String profileImageUrl;

        public KakaoUserInfo(Long id, String nickname, String profileImageUrl) {
            this.id = id;
            this.nickname = nickname;
            // this.email = email;
            this.profileImageUrl = profileImageUrl;
        }
    }
}
