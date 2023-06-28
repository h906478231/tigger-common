package cn.tigger.im.enums;

/**
 * 添加好友请求状态
 *
 * @author tigger
 * 2023/6/14 12:57
 **/
public enum AddFriendReqStatus {
    /**
     * 未处理
     */
    UN_HANDLE(0),
    /**
     * 已同意
     */
    AGREE(1),
    /**
     * 已拒绝
     */
    REJECT(2),

    /**
     * 过期得
     * // TODO: 2023/6/28 定时处理过期请求
     */
    EXPIRED(3),
    ;

    private final Integer status;

    AddFriendReqStatus(Integer status) {
        this.status = status;
    }

    public Integer getStatus() {
        return status;
    }
}
