package com.mrtlptkn.demoapp01.step03;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

public record ODataResponse<T>(
        @JsonProperty("value")
        List<T> data,
        @JsonProperty("odata.nextLink")
        String nexLink
) {
}
