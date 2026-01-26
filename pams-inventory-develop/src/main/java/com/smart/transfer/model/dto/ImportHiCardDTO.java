package com.smart.transfer.model.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Getter
@AllArgsConstructor
@NoArgsConstructor
@Setter
public class ImportHiCardDTO {

    private String cardId;
    private String nameCard;
    private String agencyRequest;
    private String dateRelease;

    @Getter
    @AllArgsConstructor
    @NoArgsConstructor
    @Setter
    public static class ImportHiCardDTOResponse {
        private String cardId;
        private String nameCard;
        private String agencyRequest;
        private String dateRelease;
        private String cardLevel;
        private String uintPrice;
    }

    @Getter
    @AllArgsConstructor
    @NoArgsConstructor
    @Setter
    public static class ImportHiCardDTOResult {
        List<ImportHiCardDTOResponse> validItems = new ArrayList<>();
        List<String> errorItems = new ArrayList<>();
    }

}
