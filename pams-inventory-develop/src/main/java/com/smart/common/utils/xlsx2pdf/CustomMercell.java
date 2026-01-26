package com.smart.common.utils.xlsx2pdf;

import lombok.Data;
//huydq - SSV - 21/05
/**
 * @author huydq
 * @date 5/19/2025
 */
@Data
public class CustomMercell {
    private int startColl;
    private int endColl;
    private int startRow;
    private int endRow;
    private boolean hasRightBoder = false;
    private boolean hasBottomBoder = false;
}
