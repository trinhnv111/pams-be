package com.smart.receipt.data.model.request.inv;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.Collection;
import java.util.Collections;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class InvReportRequest {

  private Collection<String> typeCard = Collections.emptyList();

  private Collection<String> typeProduct = Collections.emptyList();

  private Collection<String> inputForm = Collections.emptyList();

  private Collection<String> material = Collections.emptyList();

  private Collection<String> cardName;

  private LocalDate fromDate;

  private LocalDate toDate;
}
