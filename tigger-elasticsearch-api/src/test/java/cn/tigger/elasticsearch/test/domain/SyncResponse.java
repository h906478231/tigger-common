package cn.tigger.elasticsearch.test.domain;

import cn.tigger.elasticsearch.common.AbstractIndexEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.elasticsearch.annotations.Document;
import org.springframework.data.elasticsearch.annotations.Field;
import org.springframework.data.elasticsearch.annotations.FieldType;

import java.util.Date;

/**
 * 同步响应请求体
 *
 * @author tigger
 * 2022/8/5 15:45
 **/
@EqualsAndHashCode(callSuper = true)
@Data
@NoArgsConstructor
@Document(
        indexName = "test"
)
public class SyncResponse extends AbstractIndexEntity {

    @Id
    @Field(
            type = FieldType.Keyword
    )
    private String id;

    @Field(
            type = FieldType.Long
    )
    private Long code;

    @Field(
            type = FieldType.Text
    )
    private String description;

    public SyncResponse(String id, Long code, String description) {
        super("createBy", new Date().getTime(), "lastModifiedBy", new Date().getTime());
        this.id = id;
        this.code = code;
        this.description = description;
    }

    @Override
    public String obtainId() {
        return "";
    }

    @Override
    public String obtainIndex() {
        return null;
    }
}
