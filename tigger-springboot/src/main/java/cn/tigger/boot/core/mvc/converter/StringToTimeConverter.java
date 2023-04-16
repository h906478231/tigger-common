package cn.tigger.boot.core.mvc.converter;

import org.springframework.core.convert.converter.Converter;
import org.springframework.stereotype.Component;

import java.sql.Time;

/**
 * 字符串到Time类型的转换器
 *
 * @author tigger
 * 2023/4/13 8:43
 **/
@Component
public class StringToTimeConverter implements Converter<String, Time> {


    @Override
    public Time convert(String source) {
        return Time.valueOf(source);
    }
}
