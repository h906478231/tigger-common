package cn.tigger.boot.core.spring_batch.biz.lastcontact;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 *
 * @author tigger
 * 2023/8/30 16:46
 **/
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UinAndUserNameListModel {


    private String uin;
    private String wechatUserName;
    private List<String> userNameList;



}
