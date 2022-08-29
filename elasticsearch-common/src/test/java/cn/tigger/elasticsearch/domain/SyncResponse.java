package cn.tigger.elasticsearch.domain;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.junit.jupiter.params.provider.CsvFileSource;
import org.springframework.data.annotation.Id;
import org.springframework.data.elasticsearch.annotations.Document;
import org.springframework.data.elasticsearch.annotations.Field;
import org.springframework.data.elasticsearch.annotations.FieldType;

/**
 * 同步响应请求体
 *
 * @author tigger
 * 2022/8/5 15:45
 **/
@Data
@NoArgsConstructor
@AllArgsConstructor
@Document(
        indexName = "test"
)
public class SyncResponse {


    @Id
    @Field(
            type = FieldType.Keyword
    )
    private String id;
    @Field(
            type = FieldType.Long
    )
    private Integer code;

    @Field(
            type = FieldType.Text
    )
    private String description;

}
