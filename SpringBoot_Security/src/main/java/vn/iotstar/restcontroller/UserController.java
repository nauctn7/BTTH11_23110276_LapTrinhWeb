package vn.iotstar.restcontroller;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import vn.iotstar.entity.UserInfo;
import vn.iotstar.service.UserService;

@RestController
@RequiredArgsConstructor
@RequestMapping
public class UserController {
  private final UserService userService;

  // Endpoint theo slide: POST /user/new -> trả về String
  @PostMapping("/user/new")
  public String addUserSlide(@RequestBody UserInfo req) {
    userService.addUser(req);
    return "Thêm user thành công!";
  }

  // Giữ endpoint cũ để không phá tương thích: POST /users
  @PostMapping("/users")
  public UserInfo add(@RequestBody UserInfo req) {
    return userService.addUser(req);
  }
}
