package vn.iotstar.restcontroller;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import vn.iotstar.dto.AccountDto;
import vn.iotstar.entity.UserInfo;
import vn.iotstar.repository.UserInfoRepository;

import java.util.List;
import java.util.stream.Collectors;

import static org.springframework.http.HttpStatus.FORBIDDEN;

@RestController
public class CustomerController {

    private final UserInfoRepository userRepo;

    public CustomerController(UserInfoRepository userRepo) {
        this.userRepo = userRepo;
    }

    @GetMapping("/")
    public String home() {
        return "Home - please navigate to /hello or /customers";
    }

    // Theo slide: hello() để mở (permitAll)
    @GetMapping("/hello")
    public String hello() {
        return "Hello everyone";
    }

    // Danh sách tất cả tài khoản - chỉ ADMIN: trả về JSON [{"id":"001","name":"username"}, ...]
    @GetMapping({"/customers/all", "/customer/all"})
    public List<AccountDto> getAllCustomers() {
        return userRepo.findAll().stream()
                .map(u -> new AccountDto(String.format("%03d", u.getId()), u.getUsername()))
                .collect(Collectors.toList());
    }

    // Thông tin khách hàng theo mã (vd: /customers/001)
    // - USER: chỉ xem được đúng id của chính mình
    // - ADMIN: có thể xem bất kỳ id nào
    @GetMapping({"/customers/{code}", "/customer/{code}"})
    public AccountDto getCustomerByCode(@PathVariable("code") String code) {
        long requestedId = parsePaddedId(code);

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String username = auth.getName();
        boolean isAdmin = auth.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch(r -> r.equals("ROLE_ADMIN"));

        UserInfo current = userRepo.findByUsername(username)
                .orElseThrow(() -> new ResponseStatusException(FORBIDDEN, "User not found"));

        if (!isAdmin && (current.getId() == null || current.getId() != requestedId)) {
            throw new ResponseStatusException(FORBIDDEN, "You can only view your own customer record");
        }

        // Demo data: trả về chuỗi mô tả; thực tế sẽ truy vấn dữ liệu theo requestedId
        String padded = String.format("%03d", requestedId);
        return new AccountDto(padded, current.getUsername());
    }

    // Biến thể theo yêu cầu: /customers/a{id}
    // Ví dụ: /customers/a001, /customers/a12
    @GetMapping({"/customers/a{code}", "/customer/a{code}"})
    public AccountDto getCustomerByCodeWithPrefix(@PathVariable("code") String code) {
        long requestedId = parsePaddedId(code);

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String username = auth.getName();
        boolean isAdmin = auth.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch(r -> r.equals("ROLE_ADMIN"));

        UserInfo current = userRepo.findByUsername(username)
                .orElseThrow(() -> new ResponseStatusException(FORBIDDEN, "User not found"));

        if (!isAdmin && (current.getId() == null || current.getId() != requestedId)) {
            throw new ResponseStatusException(FORBIDDEN, "You can only view your own customer record");
        }

        String padded = String.format("%03d", requestedId);
        return new AccountDto(padded, current.getUsername());
    }

    // Giữ endpoint cũ (tổng quát) nếu cần: yêu cầu đăng nhập
    @GetMapping({"/customers", "/customer"})
    public List<AccountDto> getCustomerList() {
        return userRepo.findAll().stream()
                .map(u -> new AccountDto(String.format("%03d", u.getId()), u.getUsername()))
                .collect(Collectors.toList());
    }

    private long parsePaddedId(String code) {
        try {
            String trimmed = code.replaceFirst("^0+", "");
            if (trimmed.isEmpty()) trimmed = "0";
            return Long.parseLong(trimmed);
        } catch (NumberFormatException ex) {
            throw new ResponseStatusException(FORBIDDEN, "Invalid customer id format");
        }
    }
}
