package com.smart.receipt.controller.inv.fake;

import lombok.*;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RequiredArgsConstructor
@RequestMapping("/v1.0/fake")
@RestController
public class UserFakeController {

//  private int randomNumber(int min, int max) {
//    final var rnd = new SplittableRandom();
//    return rnd.nextInt(min, max);
//  }

//  @GetMapping("/users")
//  public ResponseEntity<ResponseData<Collection<UserInfo>>> getUsers(
//      GoodsReceiptNoteRequest req, Pageable pageable) {
//    final int size = randomNumber(2, 25);
//    final var users =
//        IntStream.range(0, size).mapToObj(UserInfo::create).collect(Collectors.toList());
//    return ResponseUtils.success(users);
//  }

//  @Data
//  @Builder
//  @AllArgsConstructor
//  @NoArgsConstructor
//  static class UserInfo {
//    String userName;
//    String name;
//    Long employeeId;
//    Long organizationId;
//    String breadCrumb;
//    String organizationName;
//    String mobile;
//    String positionCode;
//
//    static UserInfo create(int index) {
//      return UserInfo.builder()
//          .userName("userName_" + index)
//          .name("name_" + index)
//          .employeeId(index + 10000L)
//          .organizationId(index + 200000L)
//          .breadCrumb("breadCrumb_" + index)
//          .organizationName("organizationName_" + index)
//          .mobile("mobile_" + index)
//          .positionCode("positionCode_" + index)
//          .build();
//    }
//  }
}
