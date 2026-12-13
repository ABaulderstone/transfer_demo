package com.example.transfer_demo.fees;

import java.util.List;

public record FeeRunResponse(Long clientId, List<Long> transferIds) {

}
