package cn.tigger.boot.domin.entity.enums;

/**
 * Class Description
 * Author: lixingjia
 * Date: 2019-08-02
 * Time: 16:00
 */
public enum DeleteEnum {

    IS_DELETE_YES(1,"已删除状态标记"),
    IS_DELETE_NO(0,"未删除状态标记");

    private Integer code;

    private String msg;



    DeleteEnum(Integer code, String msg) {
        this.code = code;
        this.msg = msg;

    }

    public Integer getCode() {
        return code;
    }


}
