package cn.tigger.elasticsearch.common;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedBy;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.elasticsearch.annotations.DateFormat;
import org.springframework.data.elasticsearch.annotations.Field;
import org.springframework.data.elasticsearch.annotations.FieldType;

import java.util.Date;

/**
 * 抽象的index实体类
 *
 * @author tigger
 * 2022/8/30 15:09
 **/
@Data
@AllArgsConstructor
@NoArgsConstructor
public abstract class AbstractIndexEntity implements IndexEntity {

    @CreatedBy
    @Field(
            type = FieldType.Keyword
    )
    protected String createBy;

    @CreatedDate
    @Field(
            type = FieldType.Long
    )
    protected Long createDate;

    @LastModifiedBy
    @Field(
            type = FieldType.Keyword
    )
    protected String lastModifiedBy;

    @LastModifiedDate
    @Field(
            type = FieldType.Long
    )
    protected Long lastModifiedDate;


}
