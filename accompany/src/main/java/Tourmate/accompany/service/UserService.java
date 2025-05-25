package Tourmate.accompany.service;

import Tourmate.accompany.domain.User;
import Tourmate.accompany.repository.UserRepository;

import java.util.List;
import java.util.Optional;

public class UserService {
    private final UserRepository userRepository;
    public UserService(UserRepository userRepository){
        this.userRepository = userRepository;
    }
    //회원가입
    public Long join(User user){
        validateDuplicateUser(user);
        userRepository.save(user);
        return user.getUserId();
    }

    private void validateDuplicateUser(User user){
        userRepository.findByName(user.getName())
                .ifPresent(u -> {
                    throw new IllegalStateException("이미 존재하는 사용자이름입니다.");
                });
    }

    //전체 회원 조회
    public List<User> findUsers(){
        return userRepository.findAll();
    }
    public Optional<User> findOne(Long userId){
        return userRepository.findById(userId);
    }
}
