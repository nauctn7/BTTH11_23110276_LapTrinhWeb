package vn.iotstar.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class AccountDto {
  private String id;   // padded 3-digit string, e.g. 001
  private String name; // mapped from username
}
