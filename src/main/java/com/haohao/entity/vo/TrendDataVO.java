package com.haohao.entity.vo;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * 趋势数据VO
 *
 * @author haohao
 */
@Data
public class TrendDataVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /** 日期 */
    private String date;

    /** 数量 */
    private Long count;
}
