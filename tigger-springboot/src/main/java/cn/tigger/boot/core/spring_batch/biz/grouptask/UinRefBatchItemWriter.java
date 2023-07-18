package cn.tigger.boot.core.spring_batch.biz.grouptask;

import org.springframework.batch.item.ItemWriter;
import org.springframework.batch.item.database.BeanPropertyItemSqlParameterSourceProvider;
import org.springframework.batch.item.database.ItemSqlParameterSourceProvider;
import org.springframework.batch.item.database.JdbcBatchItemWriter;
import org.springframework.batch.item.database.support.ColumnMapItemPreparedStatementSetter;
import org.springframework.jdbc.core.JdbcOperations;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcOperations;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.core.namedparam.SqlParameterSource;

import javax.sql.DataSource;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * @author tigger
 * 2023/7/17 15:05
 **/
public class UinRefBatchItemWriter  implements ItemWriter<List<UinRefModel>> {

    protected NamedParameterJdbcOperations namedParameterJdbcTemplate;
    protected ItemSqlParameterSourceProvider<UinRefModel> provider = new BeanPropertyItemSqlParameterSourceProvider<>();

    public UinRefBatchItemWriter(DataSource dateSource) {
        this.dateSource = dateSource;
        this.namedParameterJdbcTemplate = new NamedParameterJdbcTemplate(dateSource);
    }

    private final DataSource dateSource;
    @Override
    public void write(List<? extends List<UinRefModel>> items) throws Exception {
        List<UinRefModel> result = new ArrayList<>();
        for (List<UinRefModel> item : items) {
            result.addAll(item);
        }
        SqlParameterSource[] batchArgs = new SqlParameterSource[result.size()];
        int i = 0;
        for (UinRefModel item : result) {
            batchArgs[i++] = provider.createSqlParameterSource(item);

        }
        int[] ints = namedParameterJdbcTemplate.batchUpdate("INSERT INTO group_message_task_uin_ref(Task_Id,uin) VALUES (:taskId, :uin)", batchArgs);
    }
}
