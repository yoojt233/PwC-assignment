package com.pwc.assignment.response;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class SharedResponse {
    private Integer success;

    public static SharedResponse of(Integer success) {
        SharedResponse res = new SharedResponse();

        res.success = success;

        return res;
    }
}
