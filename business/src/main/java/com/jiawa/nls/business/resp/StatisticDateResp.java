package com.jiawa.nls.business.resp;

import lombok.Data;

@Data
public class StatisticDateResp {

    private String date;

    private Integer num;

    public StatisticDateResp() {
    }

    public StatisticDateResp(String date, Integer num) {
        this.date = date;
        this.num = num;
    }

}
