package vn.iotstar.service;

import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import vn.iotstar.entity.UserInfo;
import vn.iotstar.repository.UserInfoRepository;

@Service
@RequiredArgsConstructor
public class UserService {

  private final UserInfoRepository repository;
  private final PasswordEncoder passwordEncoder;

  public UserInfo addUser(UserInfo userInfo) {
    userInfo.setPassword(passwordEncoder.encode(userInfo.getPassword()));
    if (userInfo.getRoles() == null || userInfo.getRoles().isBlank()) {
      userInfo.setRoles("ROLE_USER");
    }
    userInfo.setEnabled(true);
    return repository.save(userInfo);
  }
}
